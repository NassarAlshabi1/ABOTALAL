package com.example.core.routeros

import com.example.core.telemetry.OperationTelemetry
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.EOFException
import java.io.InputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.net.SocketTimeoutException
import java.security.MessageDigest
import javax.net.ssl.SSLHandshakeException
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

/**
 * Native MikroTik RouterOS Binary API Client (Port 8728 / 8729)
 * Implements the RouterOS Binary API used by this app's supported v6 routers.
 * The login handshake also supports legacy v6 MD5 challenge authentication.
 */
class MikroTikNativeApi(
    val host: String,
    val port: Int = 8728,
    private val connectTimeoutMs: Int = 12000,
    private val commandTimeoutMs: Int = 25000,
    private val useSsl: Boolean = false,
    private val sslSocketFactory: SSLSocketFactory? = null,
) {
    init {
        // No default-factory fallback: a raw SSLSocket without our
        // TOFU-pinning factory does no hostname verification and
        // would silently bypass pinning for a future caller.
        require(!useSsl || sslSocketFactory != null) {
            "useSsl requires the RouterOsTls socket factory"
        }
    }

    // @Volatile: abort() reads/clears these from another thread without
    // taking socketLock, while a blocking login/command holds that lock.
    @Volatile private var socket: Socket? = null
    @Volatile private var inStream: InputStream? = null
    @Volatile private var outStream: OutputStream? = null

    /** Set by [abort]; terminal for this instance (create a new one to retry). */
    @Volatile private var aborted: Boolean = false

    /** True only after the router proved login success with an explicit
     *  !done (modern or MD5-challenge). A bare open socket is NOT a session. */
    @Volatile private var authenticated: Boolean = false

    /** Test-only stream injection (mock socket); null in production. */
    @Volatile private var injectedClose: (() -> Unit)? = null

    internal constructor(
        input: InputStream,
        output: OutputStream,
        onClose: () -> Unit = {}
    ) : this(host = "mock", port = 0) {
        inStream = input
        outStream = output
        injectedClose = onClose
    }

    internal val isAuthenticated: Boolean
        get() = synchronized(socketLock) { authenticated && isSocketOpen() }

    private val socketLock = Any()

    // B12 bounds: a slow-drip or oversized reply must not hold the session
    // lock forever or exhaust memory. Internal vars let tests shrink them.
    internal var maxReplyRecords: Int = 250_000
    internal var maxReplyChars: Long = 64_000_000L
    internal var commandDeadlineMs: Long = 0L // 0 = derive from commandTimeoutMs
    @Volatile private var savedUsername: String = ""
    @Volatile private var savedPassword: String = ""

    companion object {
        private const val MAX_SENTENCE_CHARS = 8L * 1024 * 1024

        fun testSocket(host: String, port: Int, timeoutMs: Int = 5000): Pair<Boolean, String> {
            val operationId = OperationTelemetry.newOperationId()
            val startedAt = OperationTelemetry.elapsedRealtime()
            return try {
                val s = Socket()
                s.connect(InetSocketAddress(host, port), timeoutMs)
                s.close()
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.CONNECTION_RESULT,
                    operation = OperationTelemetry.Operation.ROUTER_CONNECT,
                    operationId = operationId,
                    outcome = OperationTelemetry.Outcome.SUCCESS,
                    transport = OperationTelemetry.Transport.NATIVE_API,
                    durationMs = OperationTelemetry.elapsedRealtime() - startedAt
                )
                Pair(true, "✅ تم الوصول إلى ($host) على المنفذ ($port) عبر TCP.\n\nهذا اختبار وصول للمنفذ فقط، وليس اختبار تسجيل دخول.")
            } catch (e: Exception) {
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.CONNECTION_RESULT,
                    operation = OperationTelemetry.Operation.ROUTER_CONNECT,
                    operationId = operationId,
                    outcome = if (OperationTelemetry.classify(e) == OperationTelemetry.ErrorClass.TIMEOUT) OperationTelemetry.Outcome.TIMEOUT else OperationTelemetry.Outcome.FAILURE,
                    errorClass = OperationTelemetry.classify(e),
                    transport = OperationTelemetry.Transport.NATIVE_API,
                    durationMs = OperationTelemetry.elapsedRealtime() - startedAt
                )
                val rawMsg = e.localizedMessage ?: ""

                // Diagnose alternative common ports on same host to help the user
                var openAltPort: Int? = null
                val altPorts = listOf(8728, 80, 8291, 8729).filter { it != port }
                for (alt in altPorts) {
                    try {
                        val testSock = Socket()
                        testSock.connect(InetSocketAddress(host, alt), 600)
                        testSock.close()
                        openAltPort = alt
                        break
                    } catch (_: Exception) {}
                }

                val altHint = when (openAltPort) {
                    80 -> "\n\n💡 ملاحظة تشخيصية:\nعنوان الآي بي ($host) متصل وجهاز الراوتر يعمل، والمنفذ 80 (الويب) مفتوح! ولكن منفذ الـ API ($port) مغلق.\nلتفعيله: افتح WinBox -> ثم IP -> Services -> واضغط على (api) واختر Enable (✔️)."
                    8291 -> "\n\n💡 ملاحظة تشخيصية:\nالراوتر متصل ومنفذ WinBox (8291) مفتوح! لكن منفذ الـ API ($port) لم يتم تفعيله في قائمة IP -> Services."
                    8729 -> "\n\n💡 ملاحظة تشخيصية:\nالراوتر يعمل ومنفذ API المشفر (8729) مفتوح! يرجى تجربة المنفذ 8729 مع تفعيل خيار SSL."
                    8728 -> "\n\n💡 ملاحظة تشخيصية:\nمنفذ الـ API الافتراضي (8728) مفتوح على الراوتر! يرجى استخدام المنفذ 8728 بدلاً من $port."
                    else -> ""
                }

                val friendlyMsg = when {
                    rawMsg.contains("ECONNREFUSED", ignoreCase = true) || rawMsg.contains("refused", ignoreCase = true) -> {
                        "⚠️ تم رفض الاتصال من الراوتر على المنفذ ($port).\n\n" +
                        "💡 السبب والحل:\n" +
                        "• الآي بي ($host) صحيح، لكن خدمة API معطلة في نظام الراوتر أو تعمل على منفذ مختلف.\n\n" +
                        "خطوات التفعيل عبر WinBox:\n" +
                        "1. افتح قائمة IP ثم Services\n" +
                        "2. اضغط على خدمة (api) واضغط زر تفعيل (Enable ✔️)\n" +
                        "3. تأكد أن المنفذ المحدد هناك هو $port." +
                        altHint
                    }
                    rawMsg.contains("ETIMEDOUT", ignoreCase = true) || rawMsg.contains("timed out", ignoreCase = true) -> {
                        "⚠️ انتهت مهلة الاتصال بالراوتر ($host:$port).\n\n" +
                        "💡 الأسباب المحتملة والحل:\n" +
                        "• تأكد أن الهاتف متصل بنفس شبكة الواي فاي للراوتر.\n" +
                        "• تأكد من صحة الآي بي ($host) وأنه ضمن نفس مجال شبكتك."
                    }
                    rawMsg.contains("EHOSTUNREACH", ignoreCase = true) || rawMsg.contains("No route to host", ignoreCase = true) -> {
                        "⚠️ تعذر الوصول إلى عنوان الراوتر ($host).\n\n" +
                        "💡 السبب:\n" +
                        "الهاتف غير متصل بشبكة الراوتر، أو تم إدخال آي بي خاطئ. يرجى الاتصال بشبكة الواي فاي للراوتر والمحاولة مجدداً."
                    }
                    else -> {
                        "⚠️ تعذر الاتصال بـ $host:$port\n\nالسبب: ${e.localizedMessage ?: "المنفذ مغلق أو الشبكة غير متاحة"}\n\n💡 تأكد من تشغيل خدمة api في قائمة IP -> Services في المايكروتيك." + altHint
                    }
                }
                Pair(false, friendlyMsg)
            }
        }
    }

    /** A usable session: transport open AND login proven. Callers must never
     *  treat a merely-open socket as authenticated. */
    fun isConnected(): Boolean {
        synchronized(socketLock) {
            return authenticated && isSocketOpen()
        }
    }

    private fun isSocketOpen(): Boolean {
        if (injectedClose != null) return inStream != null && outStream != null
        val s = socket
        return s != null && s.isConnected && !s.isClosed && !s.isInputShutdown && !s.isOutputShutdown
    }

    fun connect(): Boolean {
        val operationId = OperationTelemetry.newOperationId()
        val startedAt = OperationTelemetry.elapsedRealtime()
        synchronized(socketLock) {
            lastConnectError = null
            authenticated = false
            if (aborted) {
                lastConnectError = "أُلغيت محاولة الاتصال"
                return false
            }
            if (injectedClose != null) return inStream != null && outStream != null
            return try {
                val s = if (useSsl) {
                    // Explicit SSL: connect the unconnected socket with our own timeout,
                    // then force the handshake immediately so certificate problems surface
                    // here (with a clear log) instead of corrupting the first command read.
                    val ssl = requireNotNull(sslSocketFactory) {
                        "useSsl requires the RouterOsTls socket factory"
                    }.createSocket() as SSLSocket
                    // Publish before the blocking connect/handshake so abort()
                    // can close this exact socket immediately, mid-handshake.
                    socket = ssl
                    ssl.soTimeout = commandTimeoutMs
                    ssl.connect(InetSocketAddress(host, port), connectTimeoutMs)
                    try {
                        ssl.startHandshake()
                    } catch (h: SSLHandshakeException) {
                        throw h
                    }
                    ssl
                } else {
                    Socket().also { socket = it }
                }
                s.tcpNoDelay = true
                s.keepAlive = true
                s.soTimeout = commandTimeoutMs
                if (!useSsl) s.connect(InetSocketAddress(host, port), connectTimeoutMs)
                if (aborted) {
                    // abort() raced the connect and already closed s.
                    closeInternal()
                    lastConnectError = "أُلغيت محاولة الاتصال"
                    return false
                }
                socket = s
                inStream = s.getInputStream()
                outStream = s.getOutputStream()
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.CONNECTION_RESULT,
                    operation = OperationTelemetry.Operation.ROUTER_CONNECT,
                    operationId = operationId,
                    outcome = OperationTelemetry.Outcome.SUCCESS,
                    transport = if (useSsl) OperationTelemetry.Transport.NATIVE_API_SSL else OperationTelemetry.Transport.NATIVE_API,
                    durationMs = OperationTelemetry.elapsedRealtime() - startedAt
                )
                true
            } catch (e: Exception) {
                lastConnectError = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: e.javaClass.simpleName
                val errorClass = OperationTelemetry.classify(e)
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.CONNECTION_RESULT,
                    operation = OperationTelemetry.Operation.ROUTER_CONNECT,
                    operationId = operationId,
                    outcome = if (errorClass == OperationTelemetry.ErrorClass.TIMEOUT) OperationTelemetry.Outcome.TIMEOUT else OperationTelemetry.Outcome.FAILURE,
                    errorClass = errorClass,
                    transport = if (useSsl) OperationTelemetry.Transport.NATIVE_API_SSL else OperationTelemetry.Transport.NATIVE_API,
                    durationMs = OperationTelemetry.elapsedRealtime() - startedAt
                )
                closeInternal()
                false
            }
        }
    }

    fun ensureConnected(): Boolean {
        synchronized(socketLock) {
            // An aborted instance is terminal: never resurrect it with saved
            // credentials after logout/cancellation.
            if (aborted) return false
            if (isConnected()) return true
            if (savedUsername.isBlank()) return false
            closeInternal()
            if (connect()) {
                val (ok, _) = performLogin(savedUsername, savedPassword)
                if (ok) {
                    return true
                }
            }
            return false
        }
    }

    fun login(user: String, pass: String): Pair<Boolean, String> {
        synchronized(socketLock) {
            savedUsername = user
            savedPassword = pass
            if (!isSocketOpen()) {
                if (!connect()) {
                    val reason = lastConnectError?.takeIf { it.isNotBlank() }
                    return Pair(
                        false,
                        "تعذر إنشاء اتصال Socket بالراوتر على المنفذ $port" +
                            (if (reason != null) " (${reason})" else "") +
                            ". تأكد من فتح خدمة api في الراوتر والوصول إلى المنفذ الصحيح."
                    )
                }
            }
            return performLogin(user, pass)
        }
    }

    private fun performLogin(user: String, pass: String): Pair<Boolean, String> {
        val operationId = OperationTelemetry.newOperationId()
        val startedAt = OperationTelemetry.elapsedRealtime()
        fun finish(result: Pair<Boolean, String>, errorClass: OperationTelemetry.ErrorClass? = null): Pair<Boolean, String> {
            OperationTelemetry.record(
                event = OperationTelemetry.Event.AUTH_RESULT,
                operation = OperationTelemetry.Operation.ROUTER_AUTH,
                operationId = operationId,
                outcome = if (result.first) OperationTelemetry.Outcome.SUCCESS else OperationTelemetry.Outcome.FAILURE,
                errorClass = errorClass,
                transport = if (useSsl) OperationTelemetry.Transport.NATIVE_API_SSL else OperationTelemetry.Transport.NATIVE_API,
                durationMs = OperationTelemetry.elapsedRealtime() - startedAt
            )
            return result
        }
        authenticated = false
        try {
            // First attempt: Modern ROS v6.43+ and v7 direct login
            writeSentence(listOf("/login", "=name=$user", "=password=$pass"))
            val response = readSentence()

            val status = response.firstOrNull() ?: ""
            if (status == "!done") {
                // Check if challenge response was requested (Older ROS v6 pre-6.43)
                val ret = response.firstOrNull { it.startsWith("=ret=") }
                if (aborted) {
                    closeInternal()
                    return finish(Pair(false, "أُلغيت محاولة الاتصال"), OperationTelemetry.ErrorClass.CANCELLED)
                }
                if (ret != null) {
                    val challengeHex = ret.removePrefix("=ret=")
                    val challengeHash = md5Response(challengeHex, pass)
                    writeSentence(listOf("/login", "=name=$user", "=response=00$challengeHash"))
                    val resp2 = readSentence()
                    if (resp2.firstOrNull() == "!done" && !aborted) {
                        authenticated = true
                        return finish(Pair(true, "تم تسجيل الدخول بنجاح"))
                    }
                    val trap2 = resp2.firstOrNull { it.startsWith("=message=") }?.removePrefix("=message=")
                    drainUntilDoneOrClose(resp2.firstOrNull() ?: "")
                    return finish(Pair(false, trap2 ?: "اسم المستخدم أو كلمة المرور غير صحيحة"), OperationTelemetry.ErrorClass.AUTHENTICATION)
                }
                authenticated = true
                return finish(Pair(true, "تم تسجيل الدخول بنجاح"))
            }
            if (status.startsWith("!trap") || status.startsWith("!fatal")) {
                val trap = response.firstOrNull { it.startsWith("=message=") }?.removePrefix("=message=")
                    ?: "اسم المستخدم أو كلمة المرور غير صحيحة"
                // A !trap is always followed by !done. Drain it (or close) so a
                // retry can never read that leftover !done as its own success.
                drainUntilDoneOrClose(status)
                return finish(Pair(false, trap), OperationTelemetry.ErrorClass.AUTHENTICATION)
            }

            // Anything else (empty reply, EOF, unknown sentence) is a FAILED login —
            // never report success without the router's explicit !done.
            closeInternal()
            return finish(Pair(false, "استجابة غير متوقعة من الراوتر أثناء تسجيل الدخول — تأكد أن المنفذ $port مخصص لخدمة api وليس لخدمة أخرى"), OperationTelemetry.ErrorClass.PARSE)
        } catch (e: Exception) {
            closeInternal()
            return finish(Pair(false, "خطأ أثناء محاولة تسجيل الدخول: ${e.localizedMessage ?: "انتهت المهلة"}"), OperationTelemetry.classify(e))
        }
    }

    @Volatile
    private var lastConnectError: String? = null

    @Volatile
    private var lastCommandError: String? = null
    @Volatile
    private var lastErrorIsTrap = false
    @Volatile
    private var lastCommandErrorClass: OperationTelemetry.ErrorClass? = null

    /** Last !trap/!fatal/socket message recorded by [execute]; null when the last
     *  command succeeded or never ran. */
    val lastError: String?
        get() = synchronized(socketLock) { lastCommandError }

    fun execute(command: String, params: Map<String, String>): List<Map<String, String>> {
        val arr = params.map { "${it.key}=${it.value}" }.toTypedArray()
        return execute(command, *arr)
    }

    /** Like [execute] but reports !trap/!fatal/socket failures instead of silently
     *  returning partial results — use it for mutations where the caller must know
     *  whether the router actually applied the command. */
    fun executeStrict(command: String, vararg params: String): List<Map<String, String>> {
        synchronized(socketLock) {
            val res = executeInternal(command, *params)
            val err = lastCommandError
            if (err != null) throw java.io.IOException(err)
            return res
        }
    }

    fun executeStrict(command: String, params: Map<String, String>): List<Map<String, String>> {
        val arr = params.map { "${it.key}=${it.value}" }.toTypedArray()
        return executeStrict(command, *arr)
    }

    fun execute(command: String, vararg params: String): List<Map<String, String>> {
        synchronized(socketLock) { return executeInternal(command, *params) }
    }

    /** Body of [execute]; MUST be called while holding socketLock so that
     *  [lastCommandError] is observed atomically with the command's own reply. */
    private fun executeInternal(command: String, vararg params: String): List<Map<String, String>> {
        val operationId = OperationTelemetry.newOperationId()
        val startedAt = OperationTelemetry.elapsedRealtime()
        lastCommandError = null
        lastErrorIsTrap = false
        lastCommandErrorClass = null
        if (!isConnected()) {
            if (!ensureConnected()) {
                lastCommandError = "تعذر الاتصال بالراوتر لتنفيذ: $command"
                lastCommandErrorClass = OperationTelemetry.ErrorClass.NETWORK
                recordCommandResult(command, operationId, startedAt)
                return mutableListOf()
            }
        }

        val words = mutableListOf(command)
        for (p in params) {
            words.add(when {
                // Pre-formed attribute (=key=value), query (?key=value) and
                // API-attribute (.proplist=…/.tag=…) words pass through as-is:
                // prefixing "." words with "=" would send an unknown
                // attribute named ".proplist" instead of the API attribute.
                p.startsWith("=") || p.startsWith("?") || p.startsWith(".") -> p
                else -> "=$p"
            })
        }

        try {
            val result = writeAndCollect(command, words)
            recordCommandResult(command, operationId, startedAt)
            return result
        } catch (e: SocketTimeoutException) {
            // A timed-out mutation may already have been applied by RouterOS even
            // though its reply was lost. Never replay it: surface the ambiguous
            // result so callers can verify router state before trying again.
            if (OperationTelemetry.isMutationCommand(command)) {
                closeInternal()
                lastCommandError = "انتهت المهلة أثناء تنفيذ $command؛ قد يكون الراوتر نفّذ الأمر. تحقّق من الحالة قبل إعادة المحاولة."
                lastCommandErrorClass = OperationTelemetry.ErrorClass.TIMEOUT
                recordCommandResult(command, operationId, startedAt)
                return mutableListOf()
            }

            // A one-shot retry is safe for reads: reconnect + re-login, resend once.
            closeInternal()
            lastCommandError = null
            lastCommandErrorClass = null
            if (savedUsername.isNotBlank() && connect() &&
                performLogin(savedUsername, savedPassword).first
            ) {
                try {
                    val result = writeAndCollect(command, words)
                    recordCommandResult(command, operationId, startedAt, retryCount = 1)
                    return result
                } catch (e2: Exception) {
                    lastCommandError = "خطأ في تنفيذ $command: ${e2.message}"
                    lastCommandErrorClass = OperationTelemetry.classify(e2)
                    closeInternal()
                    recordCommandResult(command, operationId, startedAt, retryCount = 1)
                    return mutableListOf()
                }
            }
            lastCommandError = "انتهت مهلة الاتصال أثناء تنفيذ: $command (تعذرت إعادة المحاولة)"
            lastCommandErrorClass = OperationTelemetry.ErrorClass.TIMEOUT
            recordCommandResult(command, operationId, startedAt, retryCount = 1)
            return mutableListOf()
        } catch (e: Exception) {
            lastCommandError = "خطأ في تنفيذ $command: ${e.message}"
            lastCommandErrorClass = OperationTelemetry.classify(e)
            // Socket error: close internal socket to trigger reconnect next time
            closeInternal()
            recordCommandResult(command, operationId, startedAt)
            return mutableListOf()
        }
    }

    private fun recordCommandResult(command: String, operationId: String, startedAt: Long, retryCount: Int = 0) {
        val errorClass = lastCommandErrorClass
        if (errorClass == null && !OperationTelemetry.isMutationCommand(command)) return
        val outcome = when (errorClass) {
            OperationTelemetry.ErrorClass.TIMEOUT -> OperationTelemetry.Outcome.TIMEOUT
            null -> OperationTelemetry.Outcome.SUCCESS
            else -> OperationTelemetry.Outcome.FAILURE
        }
        OperationTelemetry.record(
            event = OperationTelemetry.Event.COMMAND_RESULT,
            operation = OperationTelemetry.Operation.ROUTER_COMMAND,
            operationId = operationId,
            outcome = outcome,
            errorClass = errorClass,
            transport = if (useSsl) OperationTelemetry.Transport.NATIVE_API_SSL else OperationTelemetry.Transport.NATIVE_API,
            commandFamily = OperationTelemetry.commandFamily(command),
            durationMs = OperationTelemetry.elapsedRealtime() - startedAt,
            retryCount = retryCount
        )
    }

    /** Sends [words] and collects !re records until !done. Throws socket/I-O errors;
     *  records !trap/!fatal into [lastCommandError] and returns what arrived so far. */
    private fun writeAndCollect(command: String, words: List<String>): List<Map<String, String>> {
        val results = mutableListOf<Map<String, String>>()
        writeSentence(words)
        val deadlineMs = if (commandDeadlineMs > 0) commandDeadlineMs
            else maxOf(60_000L, commandTimeoutMs * 4L)
        val deadlineAt = System.nanoTime() + deadlineMs * 1_000_000L
        var replyChars = 0L

        var currentRecord = mutableMapOf<String, String>()
        while (true) {
            // EOF before !done throws out of readSentence: a truncated reply is
            // an explicit error (execution unknown), never a silent success.
            if (System.nanoTime() > deadlineAt) {
                closeInternal()
                throw java.io.IOException(
                    "تجاوز رد الراوتر على $command المهلة الإجمالية (${deadlineMs / 1000} ثانية)؛ أُغلق الاتصال لحماية الجلسة")
            }
            val reply = readSentence()
            replyChars += reply.sumOf { it.length.toLong() }
            if (replyChars > maxReplyChars || results.size > maxReplyRecords) {
                closeInternal()
                throw java.io.IOException(
                    "رد الراوتر على $command تجاوز حد الحجم الآمن (${results.size} سجل)؛ أُغلق الاتصال ولم تُعرض بيانات جزئية كأنها كاملة")
            }
            val replyType = reply.firstOrNull()
                ?: throw EOFException("انقطع الاتصال قبل اكتمال رد الراوتر على $command؛ حالة التنفيذ غير مؤكدة")

            if (replyType == "!re") {
                currentRecord = mutableMapOf()
                for (word in reply.drop(1)) {
                    if (word.startsWith("=")) {
                        val parts = word.substring(1).split("=", limit = 2)
                        if (parts.size == 2) {
                            currentRecord[parts[0]] = parts[1]
                        }
                    }
                }
                results.add(currentRecord)
            } else if (replyType == "!done") {
                val doneMap = mutableMapOf<String, String>()
                for (word in reply.drop(1)) {
                    if (word.startsWith("=")) {
                        val parts = word.substring(1).split("=", limit = 2)
                        if (parts.size == 2) {
                            doneMap[parts[0]] = parts[1]
                        }
                    }
                }
                if (doneMap.isNotEmpty() && results.isEmpty()) {
                    results.add(doneMap)
                }
                break
            } else if (replyType == "!trap") {
                val msg = reply.firstOrNull { it.startsWith("=message=") }
                    ?.removePrefix("=message=") ?: "رفض الراوتر الأمر"
                lastCommandError = "فشل $command: $msg"
                lastErrorIsTrap = true
                lastCommandErrorClass = OperationTelemetry.ErrorClass.ROUTER_REJECTED
                // Drain the !done sentence that always follows !trap — otherwise the
                // next command reads it as its own reply and wrongly returns empty.
                drainUntilDoneOrClose(replyType)
                break
            } else if (replyType == "!fatal") {
                lastCommandError = "انقطع اتصال الراوتر أثناء: $command"
                lastCommandErrorClass = OperationTelemetry.ErrorClass.NETWORK
                closeInternal()
                break
            } else {
                closeInternal()
                throw java.io.IOException("رد غير متوقع من الراوتر على $command: $replyType")
            }
        }
        return results
    }

    /** True when the last command failed with !trap (router refused) rather than a
     *  transport problem. Useful for callers deciding whether to fall back. */
    fun lastErrorWasTrap(): Boolean {
        return synchronized(socketLock) { lastErrorIsTrap }
    }

    fun ping(): Boolean {
        return try {
            val res = execute("/system/identity/print")
            // Success requires BOTH a real reply and no trap/fatal recorded for it.
            val ok = res.isNotEmpty() && synchronized(socketLock) { lastCommandError } == null
            ok
        } catch (_: Exception) {
            false
        }
    }

    fun reboot(): Boolean = sendSystemCommand("/system/reboot")

    fun shutdown(): Boolean = sendSystemCommand("/system/shutdown")

    /** Sends a system-halting command (/system/reboot, /system/shutdown) and reports
     *  honestly: a !trap (e.g. missing permission) is a failure; a !done, an EOF or a
     *  connection reset right after sending means the router accepted the command and
     *  is going down. */
    private fun sendSystemCommand(command: String): Boolean {
        val operationId = OperationTelemetry.newOperationId()
        val startedAt = OperationTelemetry.elapsedRealtime()
        fun finish(accepted: Boolean): Boolean {
            val errorClass = lastCommandErrorClass
            OperationTelemetry.record(
                event = OperationTelemetry.Event.COMMAND_RESULT,
                operation = OperationTelemetry.Operation.ROUTER_COMMAND,
                operationId = operationId,
                outcome = if (accepted) OperationTelemetry.Outcome.SUCCESS else if (errorClass == OperationTelemetry.ErrorClass.TIMEOUT) OperationTelemetry.Outcome.TIMEOUT else OperationTelemetry.Outcome.FAILURE,
                errorClass = if (accepted) null else errorClass,
                transport = if (useSsl) OperationTelemetry.Transport.NATIVE_API_SSL else OperationTelemetry.Transport.NATIVE_API,
                commandFamily = OperationTelemetry.commandFamily(command),
                durationMs = OperationTelemetry.elapsedRealtime() - startedAt
            )
            return accepted
        }
        synchronized(socketLock) {
            lastCommandError = null
            lastCommandErrorClass = null
            if (!isConnected()) {
                if (!ensureConnected()) {
                    lastCommandError = "تعذر الاتصال بالراوتر لإرسال: $command"
                    lastCommandErrorClass = OperationTelemetry.ErrorClass.NETWORK
                    return finish(false)
                }
            }
            return try {
                writeSentence(listOf(command))
                val reply = readSentence()
                val first = reply.firstOrNull() ?: ""
                when {
                    first.startsWith("!trap") -> {
                        val msg = reply.firstOrNull { it.startsWith("=message=") }
                            ?.removePrefix("=message=") ?: "رفض الراوتر الأمر"
                        lastCommandError = "فشل $command: $msg"
                        lastCommandErrorClass = OperationTelemetry.ErrorClass.ROUTER_REJECTED
                        // drain trailing !done so the socket stays usable if we survived
                        drainUntilDoneOrClose(first)
                        finish(false)
                    }
                    first == "!done" -> finish(true)
                    // Empty reply / EOF after send: the router tore the connection down
                    // while executing — treat as accepted, it is going down.
                    else -> {
                        closeInternal()
                        finish(true)
                    }
                }
            } catch (e: Exception) {
                val msg = (e.message ?: "").lowercase()
                if (e is EOFException || msg.contains("reset") || msg.contains("econnreset") ||
                    msg.contains("end of stream") || msg.contains("broken pipe")
                ) {
                    // Router dropped the socket while going down — command was accepted.
                    closeInternal()
                    finish(true)
                } else if (e is SocketTimeoutException) {
                    // No reply and no close within the timeout: execution is
                    // UNCONFIRMED (B14). A rebooting router drops the socket;
                    // silence alone must not be reported as success.
                    lastCommandError = "أُرسل $command ولم يرد الراوتر؛ التنفيذ غير مؤكد — تحقق من حالة الراوتر قبل الانتظار"
                    lastCommandErrorClass = OperationTelemetry.ErrorClass.TIMEOUT
                    closeInternal()
                    finish(false)
                } else {
                    lastCommandError = "خطأ في إرسال $command: ${e.message}"
                    lastCommandErrorClass = OperationTelemetry.classify(e)
                    closeInternal()
                    finish(false)
                }
            }
        }
    }

    fun close() {
        synchronized(socketLock) {
            savedUsername = ""
            savedPassword = ""
            closeInternal()
        }
    }

    /**
     * Immediate, lock-free teardown for cancelling a connect attempt whose
     * blocking login/handshake currently holds [socketLock]: closes the
     * physical socket right now (unblocking that read/handshake with an
     * I/O error) instead of waiting for the login to return or time out.
     *
     * Safe to call repeatedly and concurrently: fields are volatile, the
     * socket reference is detached before closing, and closing an already
     * closed socket is a no-op. Terminal for this instance — [connect]
     * refuses afterwards and saved credentials are wiped, so a late
     * ensureConnected() can never resurrect an aborted session; callers
     * create a fresh instance for a new attempt. Login still requires the
     * router's explicit !done, so aborting can never fabricate success.
     */
    fun abort() {
        aborted = true
        authenticated = false
        savedUsername = ""
        savedPassword = ""
        val s = socket
        socket = null
        inStream = null
        outStream = null
        try { s?.close() } catch (_: Exception) {}
        val injected = injectedClose
        injectedClose = null
        try { injected?.invoke() } catch (_: Exception) {}
    }

    /** After a !trap, consume sentences until the trailing !done so the
     *  stream stays aligned for the next command. !fatal, EOF, or an
     *  unbounded drain closes the transport instead. */
    private fun drainUntilDoneOrClose(firstStatus: String) {
        if (firstStatus.startsWith("!fatal")) {
            closeInternal()
            return
        }
        try {
            repeat(16) {
                val drain = readSentence()
                if (drain.firstOrNull() == "!done") return
            }
            closeInternal()
        } catch (_: Exception) {
            closeInternal()
        }
    }

    private fun closeInternal() {
        authenticated = false
        try {
            socket?.close()
        } catch (_: Exception) {}
        try {
            injectedClose?.invoke()
        } catch (_: Exception) {}
        injectedClose = null
        socket = null
        inStream = null
        outStream = null
    }

    private fun writeSentence(words: List<String>) {
        val out = outStream ?: return
        for (w in words) {
            writeWord(out, w)
        }
        out.write(0) // end of sentence
        out.flush()
    }

    private fun writeWord(out: OutputStream, word: String) {
        RouterOsApiWordCodec.writeWord(out, word)
    }

    /** Reads one sentence. EOF before the empty-word terminator throws
     *  [EOFException] — including EOF with zero words — so no caller can
     *  mistake a dead connection for an empty/successful reply. */
    private fun readSentence(): List<String> {
        val list = mutableListOf<String>()
        val input = inStream ?: throw EOFException("لا يوجد اتصال مفتوح بالراوتر")
        var sentenceChars = 0L
        while (true) {
            val word = readWord(input)
                ?: throw EOFException("انقطع الاتصال بالراوتر قبل اكتمال الرد")
            if (word.isEmpty()) {
                break
            }
            // Cap enforced while streaming: 8192 words of 4 MiB each must
            // never materialize before the reply-size check runs.
            sentenceChars += word.length
            if (list.size >= 8192 || sentenceChars > MAX_SENTENCE_CHARS) {
                closeInternal()
                throw java.io.IOException("جملة رد الراوتر تجاوزت حد الحجم الآمن؛ أُغلق الاتصال")
            }
            list.add(word)
        }
        return list
    }

    private fun readWord(input: InputStream): String? {
        return RouterOsApiWordCodec.readWord(input)
    }

    private fun md5Response(challengeHex: String, pass: String): String {
        return try {
            val challengeBytes = hexStringToByteArray(challengeHex)
            val md = MessageDigest.getInstance("MD5")
            md.update(0.toByte())
            md.update(pass.toByteArray(Charsets.UTF_8))
            md.update(challengeBytes)
            val digest = md.digest()
            bytesToHex(digest)
        } catch (e: Exception) {
            ""
        }
    }

    private fun hexStringToByteArray(s: String): ByteArray {
        val len = s.length
        val data = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            data[i / 2] = ((Character.digit(s[i], 16) shl 4) + Character.digit(s[i + 1], 16)).toByte()
            i += 2
        }
        return data
    }

    private fun bytesToHex(bytes: ByteArray): String {
        val hexArray = "0123456789abcdef".toCharArray()
        val hexChars = CharArray(bytes.size * 2)
        for (j in bytes.indices) {
            val v = bytes[j].toInt() and 0xFF
            hexChars[j * 2] = hexArray[v ushr 4]
            hexChars[j * 2 + 1] = hexArray[v and 0x0F]
        }
        return String(hexChars)
    }
}
