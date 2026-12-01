package com.kongdaocat.pet

import android.Manifest
import android.annotation.SuppressLint
import android.content.ComponentCallbacks2
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.webkit.WebViewAssetLoader
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity(), KongdaoPetListener {

    private var previewWebView: WebView? = null
    private var previewReady = false
    private var previewTreatActive = false
    private var treatSessionId = 0

    private lateinit var previewBadge: TextView
    private lateinit var overlayStatusBadge: TextView
    private lateinit var overlayPermBtn: TextView
    private lateinit var a11yStatusBadge: TextView
    private lateinit var a11yPermBtn: TextView
    private lateinit var mainToggleBtn: TextView
    private lateinit var scaleValueText: TextView
    private lateinit var scaleSeekBar: SeekBar
    private lateinit var opacityValueText: TextView
    private lateinit var opacitySeekBar: SeekBar
    private lateinit var swHandover: SwitchCompat
    private lateinit var swTouchThrough: SwitchCompat
    private lateinit var swPrivacy: SwitchCompat
    private lateinit var swBubbles: SwitchCompat
    private lateinit var swShowMouse: SwitchCompat
    private lateinit var swSound: SwitchCompat
    private lateinit var swTypingSound: SwitchCompat
    private lateinit var swHeadphones: SwitchCompat
    private lateinit var swTablet: SwitchCompat
    private lateinit var swFpsEco: SwitchCompat
    private lateinit var collarLabelView: TextView
    private lateinit var collarRowView: LinearLayout
    private lateinit var nameTagContainer: LinearLayout
    private lateinit var swNameTag: SwitchCompat

    private val skinButtons = mutableMapOf<String, TextView>()
    private val langButtons = mutableMapOf<String, TextView>()
    private val collarButtons = mutableMapOf<String, TextView>()
    private val treatFlavorButtons = mutableMapOf<String, TextView>()
    private lateinit var btnTreatToggle: TextView
    private lateinit var btnRender3d: TextView
    private lateinit var btnKbdQwerty: TextView
    private lateinit var btnKbdT9: TextView
    private lateinit var btnRender3dFlat: TextView
    private lateinit var btnRender2d: TextView
    private lateinit var btnLayout65: TextView
    private lateinit var btnLayout98: TextView
    private lateinit var btnLayout108: TextView
    private lateinit var btnLayoutMac: TextView
    private lateinit var btnOrientCat: TextView
    private lateinit var btnOrientViewer: TextView
    private lateinit var btnTailSmart: TextView
    private lateinit var btnTailEdge: TextView
    private lateinit var btnTailOff: TextView
    private lateinit var btnGpAuto: TextView
    private lateinit var btnGpOn: TextView
    private lateinit var btnGpOff: TextView

    private var inAppPrivacyActive = false
    private var updatingUi = false
    private var localGpButtons = 0
    private var localGpLx = 0f
    private var localGpLy = 0f
    private var localGpRx = 0f
    private var localGpRy = 0f
    private var localGpLt = 0f
    private var localGpRt = 0f

    private fun t(key: String): String = KongdaoI18n.t(this, key)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(buildUi())
        KongdaoEventBus.register(this)
        requestNotificationPermissionIfNeeded()
        refreshAllUi()
    }

    override fun onResume() {
        super.onResume()
        previewWebView?.onResume()
        KongdaoEventBus.postMainActivityResumedChanged(true)
        refreshAllUi()
        // vivo/OriginOS 会在打开系统无障碍页时清空启用状态：
        // 若已获 WRITE_SECURE_SETTINGS（一次性电脑授权），回到 App 时自动恢复。
        if (hasSecureSettingsPermission() && !isAccessibilityEnabled()) {
            if (enableAccessibilityDirectly(showToast = false)) {
                Toast.makeText(this, t("toast_a11y_healed"), Toast.LENGTH_SHORT).show()
                refreshAllUi()
            }
        }
    }

    override fun onPause() {
        KongdaoEventBus.postMainActivityResumedChanged(false)
        stopPreviewTreat()
        previewWebView?.onPause()
        super.onPause()
    }

    override fun onStop() {
        if (!isChangingConfigurations) {
            evalPreviewJs("window.KongdaoAndroid && window.KongdaoAndroid.onTrimMemory(true);")
        }
        super.onStop()
    }

    @Suppress("DEPRECATION")
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (!previewReady) return
        val severe = level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN
        if (severe || level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_MODERATE) {
            evalPreviewJs("window.KongdaoAndroid && window.KongdaoAndroid.onTrimMemory($severe);")
        }
    }

    override fun onDestroy() {
        KongdaoEventBus.unregister(this)
        previewWebView?.destroy()
        previewWebView = null
        super.onDestroy()
    }

    override fun dispatchGenericMotionEvent(ev: MotionEvent?): Boolean {
        if (ev != null &&
            (ev.source and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK &&
            ev.action == MotionEvent.ACTION_MOVE
        ) {
            fun dz(v: Float): Float = if (abs(v) < 0.16f) 0f else v.coerceIn(-1f, 1f)
            localGpLx = dz(ev.getAxisValue(MotionEvent.AXIS_X))
            localGpLy = dz(-ev.getAxisValue(MotionEvent.AXIS_Y))
            localGpRx = dz(ev.getAxisValue(MotionEvent.AXIS_Z))
            localGpRy = dz(-ev.getAxisValue(MotionEvent.AXIS_RZ))
            val ltRaw = maxOf(
                ev.getAxisValue(MotionEvent.AXIS_LTRIGGER),
                ev.getAxisValue(MotionEvent.AXIS_BRAKE)
            ).coerceIn(0f, 1f)
            val rtRaw = maxOf(
                ev.getAxisValue(MotionEvent.AXIS_RTRIGGER),
                ev.getAxisValue(MotionEvent.AXIS_GAS)
            ).coerceIn(0f, 1f)
            localGpLt = if (ltRaw < 0.08f) 0f else ltRaw
            localGpRt = if (rtRaw < 0.08f) 0f else rtRaw
            val hatX = ev.getAxisValue(MotionEvent.AXIS_HAT_X)
            val hatY = ev.getAxisValue(MotionEvent.AXIS_HAT_Y)
            localGpButtons = localGpButtons and (0x0F shl 6).inv()
            if (hatY < -0.5f) localGpButtons = localGpButtons or (1 shl 6)
            if (hatY > 0.5f) localGpButtons = localGpButtons or (1 shl 7)
            if (hatX < -0.5f) localGpButtons = localGpButtons or (1 shl 8)
            if (hatX > 0.5f) localGpButtons = localGpButtons or (1 shl 9)
            postLocalGamepadSnapshot()
        }
        return super.dispatchGenericMotionEvent(ev)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if ((event.source and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
            (event.source and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
        ) {
            val isDown = event.action == KeyEvent.ACTION_DOWN
            val isUp = event.action == KeyEvent.ACTION_UP
            if (isDown || isUp) {
                val mask = when (event.keyCode) {
                    KeyEvent.KEYCODE_BUTTON_A -> 1 shl 0
                    KeyEvent.KEYCODE_BUTTON_B -> 1 shl 1
                    KeyEvent.KEYCODE_BUTTON_X -> 1 shl 2
                    KeyEvent.KEYCODE_BUTTON_Y -> 1 shl 3
                    KeyEvent.KEYCODE_BUTTON_L1 -> 1 shl 4
                    KeyEvent.KEYCODE_BUTTON_R1 -> 1 shl 5
                    KeyEvent.KEYCODE_DPAD_UP -> 1 shl 6
                    KeyEvent.KEYCODE_DPAD_DOWN -> 1 shl 7
                    KeyEvent.KEYCODE_DPAD_LEFT -> 1 shl 8
                    KeyEvent.KEYCODE_DPAD_RIGHT -> 1 shl 9
                    KeyEvent.KEYCODE_BUTTON_START -> 1 shl 10
                    KeyEvent.KEYCODE_BUTTON_SELECT -> 1 shl 11
                    else -> 0
                }
                if (mask != 0) {
                    localGpButtons = if (isDown) localGpButtons or mask else localGpButtons and mask.inv()
                    postLocalGamepadSnapshot()
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private fun postLocalGamepadSnapshot() {
        val hasInput = localGpButtons != 0 ||
            abs(localGpLx) > 0.01f || abs(localGpLy) > 0.01f ||
            abs(localGpRx) > 0.01f || abs(localGpRy) > 0.01f ||
            localGpLt > 0.01f || localGpRt > 0.01f
        val json = JSONObject().apply {
            put("active", hasInput)
            put("lx", localGpLx.toDouble())
            put("ly", localGpLy.toDouble())
            put("rx", localGpRx.toDouble())
            put("ry", localGpRy.toDouble())
            put("lt", localGpLt.toDouble())
            put("rt", localGpRt.toDouble())
            put("buttons", localGpButtons)
        }.toString()
        KongdaoEventBus.postGamepadState(json)
    }

    private fun dp(v: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics)
            .roundToInt()

    private fun roundedBg(fill: Int, radiusDp: Int, strokeColor: Int = 0, strokeDp: Int = 0): GradientDrawable {
        return GradientDrawable().apply {
            setColor(fill)
            cornerRadius = dp(radiusDp).toFloat()
            if (strokeDp > 0) setStroke(dp(strokeDp), strokeColor)
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }
    }

    private fun isAccessibilityEnabled(): Boolean {
        // 以系统真实状态为唯一依据：服务被系统停用后，进程内的连接标志可能残留，
        // 会导致 UI 显示"已开启"而实际不生效（打字不联动）。
        val expected = ComponentName(this, KongdaoAccessibilityService::class.java).flattenToString()
        val enabled = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabled.split(':').any { it.equals(expected, ignoreCase = true) }
    }

    private fun isPreviewPrivacyActive(): Boolean =
        (inAppPrivacyActive || KongdaoEventBus.privacyActive.get()) &&
            KongdaoPrefs.isPrivacyGuardEnabled(this)

    private fun startPreviewTreat() {
        if (KongdaoPrefs.getBreed(this) == "dafeiyu") {
            if (previewTreatActive) stopPreviewTreat()
            Toast.makeText(this, t("toast_treat_dafeiyu"), Toast.LENGTH_SHORT).show()
            return
        }
        if (isPreviewPrivacyActive()) {
            if (previewTreatActive) stopPreviewTreat()
            return
        }
        treatSessionId += 1
        previewTreatActive = true
        refreshTreatUi()
        val flavor = JSONObject.quote(KongdaoPrefs.getTreatFlavor(this))
        evalPreviewJs("window.KongdaoAndroid && window.KongdaoAndroid.startTreat($flavor, $treatSessionId);")
    }

    private fun stopPreviewTreat() {
        treatSessionId += 1
        previewTreatActive = false
        evalPreviewJs("window.KongdaoAndroid && window.KongdaoAndroid.stopTreat($treatSessionId);")
        refreshTreatUi()
    }

    private fun refreshTreatUi() {
        if (!::previewBadge.isInitialized || !::btnTreatToggle.isInitialized) return
        previewBadge.text = if (previewTreatActive) t("preview_treat_hint") else t("preview_hint")
        if (previewTreatActive) {
            btnTreatToggle.text = t("btn_feed_stop")
            btnTreatToggle.setTextColor(0xFFFF9696.toInt())
            btnTreatToggle.background = roundedBg(0x2BFF5C5C, 10, 0x66FF5C5C, 1)
        } else {
            btnTreatToggle.text = t("btn_feed_start")
            btnTreatToggle.setTextColor(0xFF0B0E15.toInt())
            btnTreatToggle.background = roundedBg(0xFFFFAE42.toInt(), 10)
        }
    }

    @SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
    private fun buildUi(): View {
        // 设置页（第二页）
        val scroll = ScrollView(this).apply {
            setBackgroundColor(0xFF0B0E15.toInt())
            isFillViewport = true
            visibility = View.GONE
        }

        // 宠物页（第一页）：只放预览与开关，避免整页超长滚动
        val petScroll = ScrollView(this).apply {
            setBackgroundColor(0xFF0B0E15.toInt())
            isFillViewport = true
        }
        val petRoot = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(28))
        }
        ViewCompat.setOnApplyWindowInsetsListener(petRoot) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            v.setPadding(
                dp(18) + bars.left,
                dp(16) + bars.top,
                dp(18) + bars.right,
                dp(28) + bars.bottom
            )
            insets
        }
        petScroll.addView(
            petRoot,
            ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        )

        // 更多页（第三页）：权限、功能开关、语言、关于
        val moreScroll = ScrollView(this).apply {
            setBackgroundColor(0xFF0B0E15.toInt())
            isFillViewport = true
            visibility = View.GONE
        }
        val moreRoot = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(28))
        }
        ViewCompat.setOnApplyWindowInsetsListener(moreRoot) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            v.setPadding(
                dp(18) + bars.left,
                dp(16) + bars.top,
                dp(18) + bars.right,
                dp(28) + bars.bottom
            )
            insets
        }
        moreScroll.addView(
            moreRoot,
            ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        )

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(28))
        }
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val imeVisible = insets.isVisible(WindowInsetsCompat.Type.ime())
            KongdaoEventBus.postInAppImeVisibilityChanged(imeVisible)
            v.setPadding(
                dp(18) + bars.left,
                dp(16) + bars.top,
                dp(18) + bars.right,
                dp(28) + bars.bottom
            )
            insets
        }
        scroll.addView(
            root,
            ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        )

        // Header
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val titleCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        titleCol.addView(TextView(this).apply {
            text = "🐈‍⬛ KongdaoCat Android"
            setTextColor(0xFFF4F6FA.toInt())
            textSize = 23f
            typeface = Typeface.DEFAULT_BOLD
        })
        titleCol.addView(TextView(this).apply {
            text = t("subtitle")
            setTextColor(0xFF8F9DB5.toInt())
            textSize = 12.5f
            setPadding(0, dp(2), 0, 0)
        })
        header.addView(titleCol)
        header.addView(TextView(this).apply {
            text = t("skins_badge")
            setTextColor(0xFF0B0E15.toInt())
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            background = roundedBg(0xFFC8F538.toInt(), 99)
            setPadding(dp(11), dp(5), dp(11), dp(5))
        })
        petRoot.addView(header)

        // Live Interactive Preview Card
        val previewCard = FrameLayout(this).apply {
            background = roundedBg(0xFF131824.toInt(), 20, 0x33FFFFFF, 1)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(238)).apply {
                topMargin = dp(14)
            }
        }
        val loadingLabel = TextView(this).apply {
            text = t("waking")
            setTextColor(0xFF8F9DB5.toInt())
            textSize = 13.5f
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        }
        previewCard.addView(loadingLabel)
        previewBadge = TextView(this).apply {
            text = t("preview_hint")
            setTextColor(0xFFA9B7CE.toInt())
            textSize = 11.5f
            background = roundedBg(0x9910141F.toInt(), 99, 0x26FFFFFF, 1)
            setPadding(dp(10), dp(4), dp(10), dp(4))
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP or Gravity.START
            ).apply {
                setMargins(dp(12), dp(10), 0, 0)
            }
        }
        previewCard.addView(previewBadge)
        previewCard.postDelayed({
            if (isFinishing || isDestroyed) return@postDelayed
            val assetLoader = WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
                .build()
            val rubSlop = dp(8).toFloat()
            val rubSlopSq = rubSlop * rubSlop
            var downX = 0f
            var downY = 0f
            var downAt = 0L
            var rubbing = false
            var lastMoveJsAt = 0L
            val wv = WebView(this).apply {
                setBackgroundColor(Color.TRANSPARENT)
                overScrollMode = View.OVER_SCROLL_NEVER
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                settings.cacheMode = WebSettings.LOAD_DEFAULT
                addJavascriptInterface(object {
                    @JavascriptInterface
                    fun onTreatEnded() {
                        runOnUiThread {
                            previewTreatActive = false
                            refreshTreatUi()
                        }
                    }

                    @JavascriptInterface
                    fun onTreatEndedWithSession(sessionId: Int) {
                        runOnUiThread {
                            if (sessionId != treatSessionId) return@runOnUiThread
                            previewTreatActive = false
                            refreshTreatUi()
                        }
                    }

                    @JavascriptInterface
                    fun onTreatSyncActive(active: Boolean, sessionId: Int) {
                        runOnUiThread {
                            if (sessionId != treatSessionId) return@runOnUiThread
                            if (previewTreatActive != active) {
                                previewTreatActive = active
                                refreshTreatUi()
                            }
                        }
                    }

                    @JavascriptInterface
                    fun onMemoryTrimHint() {
                        runOnUiThread {
                            previewWebView?.clearCache(false)
                        }
                    }
                }, "KongdaoAndroidHost")
                webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(
                        view: WebView,
                        request: WebResourceRequest
                    ): WebResourceResponse? = assetLoader.shouldInterceptRequest(request.url)

                    override fun onPageFinished(view: WebView?, url: String?) {
                        previewReady = true
                        loadingLabel.visibility = View.GONE
                        syncPreviewJs()
                        if (previewTreatActive) {
                            val flavor = JSONObject.quote(KongdaoPrefs.getTreatFlavor(this@MainActivity))
                            evalPreviewJs("window.KongdaoAndroid && window.KongdaoAndroid.startTreat($flavor, $treatSessionId);")
                        }
                    }
                }
                loadUrl("https://appassets.androidplatform.net/assets/web/android-web.html")
                setOnTouchListener { v, ev ->
                    val w = v.width.coerceAtLeast(1).toFloat()
                    val h = v.height.coerceAtLeast(1).toFloat()
                    val nx = (if (ev.x.isFinite()) ev.x / w else 0.5f).coerceIn(0f, 1f)
                    val ny = (if (ev.y.isFinite()) ev.y / h else 0.5f).coerceIn(0f, 1f)
                    when (ev.actionMasked) {
                        MotionEvent.ACTION_DOWN -> {
                            KongdaoEventBus.markPetTouchDown()
                            v.parent?.requestDisallowInterceptTouchEvent(true)
                            downX = ev.x
                            downY = ev.y
                            downAt = System.currentTimeMillis()
                            rubbing = false
                            lastMoveJsAt = 0L
                            evalPreviewJs("window.KongdaoAndroid && window.KongdaoAndroid.onPreviewTouch('down', $nx, $ny, false, false);")
                            true
                        }
                        MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_POINTER_UP -> {
                            v.parent?.requestDisallowInterceptTouchEvent(true)
                            true
                        }
                        MotionEvent.ACTION_MOVE -> {
                            v.parent?.requestDisallowInterceptTouchEvent(true)
                            val dx = ev.x - downX
                            val dy = ev.y - downY
                            if (!rubbing && (dx * dx + dy * dy) >= rubSlopSq) {
                                rubbing = true
                            }
                            val now = System.currentTimeMillis()
                            if (now - lastMoveJsAt >= 16L) {
                                lastMoveJsAt = now
                                evalPreviewJs("window.KongdaoAndroid && window.KongdaoAndroid.onPreviewTouch('move', $nx, $ny, $rubbing, false);")
                            }
                            true
                        }
                        MotionEvent.ACTION_UP -> {
                            v.parent?.requestDisallowInterceptTouchEvent(false)
                            val wasRubbing = rubbing
                            rubbing = false
                            val isTap = !wasRubbing && (System.currentTimeMillis() - downAt) < 450L
                            evalPreviewJs("window.KongdaoAndroid && window.KongdaoAndroid.onPreviewTouch('up', $nx, $ny, $wasRubbing, $isTap);")
                            true
                        }
                        MotionEvent.ACTION_CANCEL -> {
                            v.parent?.requestDisallowInterceptTouchEvent(false)
                            val wasRubbing = rubbing
                            rubbing = false
                            evalPreviewJs("window.KongdaoAndroid && window.KongdaoAndroid.onPreviewTouch('cancel', $nx, $ny, $wasRubbing, false);")
                            true
                        }
                        else -> false
                    }
                }
            }
            previewWebView = wv
            previewCard.addView(
                wv,
                0,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            )
        }, 120L)
        petRoot.addView(previewCard)

        // Primary Start / Stop Floating Pet Button
        mainToggleBtn = TextView(this).apply {
            text = t("btn_start")
            gravity = Gravity.CENTER
            textSize = 16.5f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFF0B0E15.toInt())
            background = roundedBg(0xFFC8F538.toInt(), 16)
            setPadding(dp(16), dp(15), dp(16), dp(15))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(14)
            }
            setOnClickListener { onClickMainToggle() }
        }
        petRoot.addView(mainToggleBtn)

        // 2-Step Permission Setup Card
        val permCard = makeCard(moreRoot, t("card_perms"))
        val (ovBadge, ovBtn) = addPermissionRow(
            permCard,
            t("perm_overlay_title"),
            t("perm_overlay_desc"),
            t("btn_enable")
        ) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }
        overlayStatusBadge = ovBadge
        overlayPermBtn = ovBtn

        addDivider(permCard)

        val (a11yBadge, a11yBtn) = addPermissionRow(
            permCard,
            t("perm_a11y_title"),
            t("perm_a11y_desc"),
            t("btn_enable")
        ) {
            if (!enableAccessibilityDirectly(showToast = true)) {
                Toast.makeText(this, t("toast_a11y_guide"), Toast.LENGTH_LONG).show()
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            } else {
                refreshAllUi()
            }
        }
        a11yStatusBadge = a11yBadge
        a11yPermBtn = a11yBtn

        // About: 版本 / 检查更新 / 官网 / 联系方式
        val aboutCard = makeCard(moreRoot, t("card_about"))
        aboutCard.addView(TextView(this).apply {
            text = "${t("about_version")}  ${currentVersionName()}"
            setTextColor(0xFFDCE6F5.toInt())
            textSize = 14f
            setPadding(0, 0, 0, dp(2))
        })
        val aboutBtnRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(10), 0, 0)
        }
        aboutBtnRow.addView(makeGhostButton(t("btn_check_update")) { checkForUpdates() })
        aboutBtnRow.addView(makeGhostButton(t("btn_official_site")) { openUrl(OFFICIAL_SITE_URL) })
        aboutCard.addView(aboutBtnRow)
        val qqRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(12), 0, 0)
        }
        qqRow.addView(makeGhostButton(t("about_contact")) { openQQ(QQ_NUMBER) })
        aboutCard.addView(qqRow)

        // Skin, Render Mode, Collar & Treat Feeding Card
        val skinCard = makeCard(root, t("card_skin"))
        val skinScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }
        val skinRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        KongdaoPrefs.SKINS.forEachIndexed { idx, skin ->
            val btn = TextView(this).apply {
                text = "${skin.emoji} ${KongdaoI18n.skinName(this@MainActivity, skin.id)}"
                textSize = 13.5f
                typeface = Typeface.DEFAULT_BOLD
                setPadding(dp(14), dp(9), dp(14), dp(9))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    if (idx > 0) leftMargin = dp(8)
                }
                setOnClickListener {
                    KongdaoPrefs.setBreed(this@MainActivity, skin.id)
                    if (skin.id == "dafeiyu" && previewTreatActive) {
                        stopPreviewTreat()
                    }
                    KongdaoEventBus.postSettingsChanged()
                    refreshAllUi()
                }
            }
            skinButtons[skin.id] = btn
            skinRow.addView(btn)
        }
        skinScroll.addView(skinRow)
        skinCard.addView(skinScroll)

        addSubLabel(skinCard, t("label_render"))
        val renderRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
        }
        btnRender3d = makeSegButton(t("render_3d")) {
            KongdaoPrefs.setRenderMode(this, "3d")
            KongdaoEventBus.postSettingsChanged()
            refreshAllUi()
        }
        btnRender3dFlat = makeSegButton(t("render_3d_flat")) {
            KongdaoPrefs.setRenderMode(this, "3d-flat")
            KongdaoEventBus.postSettingsChanged()
            refreshAllUi()
        }
        btnRender2d = makeSegButton(t("render_2d")) {
            KongdaoPrefs.setRenderMode(this, "2d")
            KongdaoEventBus.postSettingsChanged()
            refreshAllUi()
        }
        renderRow.addView(btnRender3d)
        renderRow.addView(btnRender3dFlat)
        renderRow.addView(btnRender2d)
        skinCard.addView(renderRow)

        addSubLabel(skinCard, t("label_keyboard"))
        val kbdRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
        }
        btnKbdQwerty = makeSegButton(t("kbd_qwerty")) {
            KongdaoPrefs.setKeyboardMode(this, "qwerty")
            refreshAllUi()
        }
        btnKbdT9 = makeSegButton(t("kbd_t9")) {
            KongdaoPrefs.setKeyboardMode(this, "t9")
            refreshAllUi()
        }
        kbdRow.addView(btnKbdQwerty)
        kbdRow.addView(btnKbdT9)
        skinCard.addView(kbdRow)

        collarLabelView = addSubLabel(skinCard, t("label_collar"))
        val collarRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
        }
        listOf(
            "none" to t("collar_none"),
            "red" to t("collar_red"),
            "blue" to t("collar_blue"),
            "pink" to t("collar_pink"),
            "green" to t("collar_green")
        ).forEach { (id, label) ->
            val b = makeSegButton(label) {
                KongdaoPrefs.setCollarColor(this, id)
                KongdaoEventBus.postSettingsChanged()
                refreshAllUi()
            }
            collarButtons[id] = b
            collarRow.addView(b)
        }
        collarRowView = collarRow
        skinCard.addView(collarRow)

        nameTagContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(10) }
        }
        swNameTag = addSwitchRow(
            nameTagContainer,
            t("sw_nametag_title"),
            t("sw_nametag_desc")
        ) { checked ->
            val curBreed = KongdaoPrefs.getBreed(this)
            KongdaoPrefs.setNameTagHidden(this, curBreed, !checked)
            KongdaoEventBus.postSettingsChanged()
        }
        skinCard.addView(nameTagContainer)

        addSubLabel(skinCard, t("label_treat"))
        val treatFlavorRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
        }
        listOf(
            "tuna" to t("treat_tuna"),
            "salmon" to t("treat_salmon"),
            "chicken" to t("treat_chicken"),
            "bonito" to t("treat_bonito")
        ).forEach { (flavor, label) ->
            val b = makeSegButton(label) {
                KongdaoPrefs.setTreatFlavor(this, flavor)
                refreshAllUi()
            }
            treatFlavorButtons[flavor] = b
            treatFlavorRow.addView(b)
        }
        skinCard.addView(treatFlavorRow)
        btnTreatToggle = TextView(this).apply {
            text = t("btn_feed_start")
            gravity = Gravity.CENTER
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(12), dp(10), dp(12), dp(10))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
            setOnClickListener {
                if (previewTreatActive) stopPreviewTreat() else startPreviewTreat()
            }
        }
        skinCard.addView(btnTreatToggle)

        // Keyboard Layout & Scale Card
        val styleCard = makeCard(root, t("card_style"))

        val kbRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        btnLayout65 = makeSegButton(t("kb_65")) {
            KongdaoPrefs.setLayout(this, "65")
            KongdaoEventBus.postSettingsChanged()
            refreshAllUi()
        }
        btnLayout98 = makeSegButton(t("kb_98")) {
            KongdaoPrefs.setLayout(this, "98")
            KongdaoEventBus.postSettingsChanged()
            refreshAllUi()
        }
        btnLayout108 = makeSegButton(t("kb_108")) {
            KongdaoPrefs.setLayout(this, "108")
            KongdaoEventBus.postSettingsChanged()
            refreshAllUi()
        }
        btnLayoutMac = makeSegButton(t("kb_mac")) {
            KongdaoPrefs.setLayout(this, "macbook")
            KongdaoEventBus.postSettingsChanged()
            refreshAllUi()
        }
        kbRow.addView(btnLayout65)
        kbRow.addView(btnLayout98)
        kbRow.addView(btnLayout108)
        kbRow.addView(btnLayoutMac)
        styleCard.addView(kbRow)

        val orientRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
        }
        btnOrientCat = makeSegButton(t("orient_cat")) {
            KongdaoPrefs.setOrientation(this, "cat")
            KongdaoEventBus.postSettingsChanged()
            refreshAllUi()
        }
        btnOrientViewer = makeSegButton(t("orient_viewer")) {
            KongdaoPrefs.setOrientation(this, "viewer")
            KongdaoEventBus.postSettingsChanged()
            refreshAllUi()
        }
        orientRow.addView(btnOrientCat)
        orientRow.addView(btnOrientViewer)
        styleCard.addView(orientRow)

        addSubLabel(styleCard, t("label_tail"))
        val tailSegRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
        }
        btnTailSmart = makeSegButton(t("tail_smart")) {
            KongdaoPrefs.setTailKeyMode(this, "smart")
            KongdaoEventBus.postSettingsChanged()
            refreshAllUi()
        }
        btnTailEdge = makeSegButton(t("tail_edge")) {
            KongdaoPrefs.setTailKeyMode(this, "edge")
            KongdaoEventBus.postSettingsChanged()
            refreshAllUi()
        }
        btnTailOff = makeSegButton(t("tail_off")) {
            KongdaoPrefs.setTailKeyMode(this, "off")
            KongdaoEventBus.postSettingsChanged()
            refreshAllUi()
        }
        tailSegRow.addView(btnTailSmart)
        tailSegRow.addView(btnTailEdge)
        tailSegRow.addView(btnTailOff)
        styleCard.addView(tailSegRow)

        val scaleHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(16) }
        }
        scaleHeader.addView(TextView(this).apply {
            text = t("label_scale")
            setTextColor(0xFFE6ECF7.toInt())
            textSize = 14f
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        scaleValueText = TextView(this).apply {
            text = "78%"
            setTextColor(0xFFC8F538.toInt())
            textSize = 13.5f
            typeface = Typeface.DEFAULT_BOLD
            background = roundedBg(0x16C8F538, 8)
            setPadding(dp(8), dp(3), dp(8), dp(3))
            setOnClickListener {
                KongdaoPrefs.setScale(this@MainActivity, 0.78f)
                KongdaoEventBus.postSettingsChanged()
                refreshAllUi()
                Toast.makeText(this@MainActivity, t("toast_scale_reset"), Toast.LENGTH_SHORT).show()
            }
        }
        scaleHeader.addView(scaleValueText)
        styleCard.addView(scaleHeader)

        scaleSeekBar = SeekBar(this).apply {
            max = 105
            progress = (KongdaoPrefs.getScale(this@MainActivity) * 100).roundToInt() - 35
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(6) }
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val pct = (progress + 35).coerceIn(35, 140)
                    scaleValueText.text = "$pct%"
                    if (fromUser) {
                        KongdaoPrefs.setScale(this@MainActivity, pct / 100f)
                        KongdaoEventBus.postSettingsChanged()
                    }
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        styleCard.addView(scaleSeekBar)

        val opacityHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(12) }
        }
        opacityHeader.addView(TextView(this).apply {
            text = t("label_opacity")
            setTextColor(0xFFE6ECF7.toInt())
            textSize = 14f
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        opacityValueText = TextView(this).apply {
            text = "100%"
            setTextColor(0xFFC8F538.toInt())
            textSize = 13.5f
            typeface = Typeface.DEFAULT_BOLD
            background = roundedBg(0x16C8F538, 8)
            setPadding(dp(8), dp(3), dp(8), dp(3))
            setOnClickListener {
                KongdaoPrefs.setOpacity(this@MainActivity, 1.0f)
                KongdaoEventBus.postSettingsChanged()
                refreshAllUi()
                Toast.makeText(this@MainActivity, t("toast_opacity_reset"), Toast.LENGTH_SHORT).show()
            }
        }
        opacityHeader.addView(opacityValueText)
        styleCard.addView(opacityHeader)

        opacitySeekBar = SeekBar(this).apply {
            max = 80
            progress = (KongdaoPrefs.getOpacity(this@MainActivity) * 100).roundToInt() - 20
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(6) }
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val pct = (progress + 20).coerceIn(20, 100)
                    opacityValueText.text = "$pct%"
                    if (fromUser) {
                        KongdaoPrefs.setOpacity(this@MainActivity, pct / 100f)
                        KongdaoEventBus.postSettingsChanged()
                    }
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        styleCard.addView(opacitySeekBar)

        val resetPosRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(12) }
        }
        resetPosRow.addView(TextView(this).apply {
            text = t("label_reset_pos")
            setTextColor(0xFF8C9AB3.toInt())
            textSize = 12f
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                rightMargin = dp(8)
            }
        })
        resetPosRow.addView(TextView(this).apply {
            text = t("btn_reset_pos")
            setTextColor(0xFFDCE4F2.toInt())
            textSize = 12.5f
            typeface = Typeface.DEFAULT_BOLD
            background = roundedBg(0x18FFFFFF, 10, 0x26FFFFFF, 1)
            setPadding(dp(12), dp(7), dp(12), dp(7))
            setOnClickListener {
                KongdaoPrefs.clearOverlayPos(this@MainActivity)
                if (KongdaoEventBus.overlayRunning.get()) {
                    val intent = Intent(this@MainActivity, KongdaoOverlayService::class.java)
                        .setAction(KongdaoOverlayService.ACTION_RESET_POS)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        startForegroundService(intent)
                    } else {
                        startService(intent)
                    }
                }
                Toast.makeText(this@MainActivity, t("toast_pos_reset"), Toast.LENGTH_SHORT).show()
            }
        })
        styleCard.addView(resetPosRow)

        // Switches & Peripherals Card
        val switchCard = makeCard(moreRoot, t("card_switches"))
        swHandover = addSwitchRow(
            switchCard,
            t("sw_handover_title"),
            t("sw_handover_desc")
        ) { checked ->
            KongdaoPrefs.setLaoWuHandoverEnabled(this, checked)
            KongdaoEventBus.postSettingsChanged()
        }
        addDivider(switchCard)
        swTouchThrough = addSwitchRow(
            switchCard,
            t("sw_lock_title"),
            t("sw_lock_desc")
        ) { checked ->
            KongdaoPrefs.setTouchThroughLocked(this, checked)
            KongdaoEventBus.postSettingsChanged()
        }
        addDivider(switchCard)
        swPrivacy = addSwitchRow(
            switchCard,
            t("sw_privacy_title"),
            t("sw_privacy_desc")
        ) { checked ->
            KongdaoPrefs.setPrivacyGuardEnabled(this, checked)
            KongdaoEventBus.postSettingsChanged()
        }
        addDivider(switchCard)
        swBubbles = addSwitchRow(
            switchCard,
            t("sw_bubbles_title"),
            t("sw_bubbles_desc")
        ) { checked ->
            KongdaoPrefs.setShowKeyBubbles(this, checked)
            KongdaoEventBus.postSettingsChanged()
        }
        addDivider(switchCard)
        swShowMouse = addSwitchRow(
            switchCard,
            t("sw_mouse_title"),
            t("sw_mouse_desc")
        ) { checked ->
            KongdaoPrefs.setShowMouse(this, checked)
            KongdaoEventBus.postSettingsChanged()
        }
        addDivider(switchCard)
        swSound = addSwitchRow(
            switchCard,
            t("sw_sound_title"),
            t("sw_sound_desc")
        ) { checked ->
            KongdaoPrefs.setSoundEnabled(this, checked)
            KongdaoEventBus.postSettingsChanged()
        }
        addDivider(switchCard)
        swTypingSound = addSwitchRow(
            switchCard,
            t("sw_typing_title"),
            t("sw_typing_desc")
        ) { checked ->
            KongdaoPrefs.setTypingSoundEnabled(this, checked)
            KongdaoEventBus.postSettingsChanged()
        }
        addDivider(switchCard)
        swHeadphones = addSwitchRow(
            switchCard,
            t("sw_headphones_title"),
            t("sw_headphones_desc")
        ) { checked ->
            KongdaoPrefs.setHeadphonesEnabled(this, checked)
            KongdaoEventBus.postSettingsChanged()
        }
        addDivider(switchCard)
        addSubLabel(switchCard, t("label_gamepad"), topMarginDp = 2)
        val gpRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
        }
        btnGpAuto = makeSegButton(t("gp_auto")) {
            KongdaoPrefs.setGamepadMode(this, "auto")
            KongdaoEventBus.postSettingsChanged()
            refreshAllUi()
        }
        btnGpOn = makeSegButton(t("gp_on")) {
            KongdaoPrefs.setGamepadMode(this, "on")
            KongdaoEventBus.postSettingsChanged()
            refreshAllUi()
        }
        btnGpOff = makeSegButton(t("gp_off")) {
            KongdaoPrefs.setGamepadMode(this, "off")
            KongdaoEventBus.postSettingsChanged()
            refreshAllUi()
        }
        gpRow.addView(btnGpAuto)
        gpRow.addView(btnGpOn)
        gpRow.addView(btnGpOff)
        switchCard.addView(gpRow)
        addDivider(switchCard)
        swTablet = addSwitchRow(
            switchCard,
            t("sw_tablet_title"),
            t("sw_tablet_desc")
        ) { checked ->
            KongdaoPrefs.setTabletEnabled(this, checked)
            KongdaoEventBus.postSettingsChanged()
        }
        addDivider(switchCard)
        swFpsEco = addSwitchRow(
            switchCard,
            t("sw_fps_title"),
            t("sw_fps_desc")
        ) { checked ->
            KongdaoPrefs.setFpsCap(this, if (checked) 30 else 0)
            KongdaoEventBus.postSettingsChanged()
        }

        // 9-Language Selector Card
        val langCard = makeCard(moreRoot, t("card_lang"))
        val langScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }
        val langRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        KongdaoI18n.LANG_OPTIONS.forEachIndexed { idx, opt ->
            val btn = TextView(this).apply {
                text = opt.label
                textSize = 12.5f
                typeface = Typeface.DEFAULT_BOLD
                setPadding(dp(12), dp(8), dp(12), dp(8))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    if (idx > 0) leftMargin = dp(6)
                }
                setOnClickListener {
                    if (KongdaoPrefs.getLanguage(this@MainActivity) != opt.code) {
                        KongdaoPrefs.setLanguage(this@MainActivity, opt.code)
                        KongdaoEventBus.postSettingsChanged()
                        recreate()
                    }
                }
            }
            langButtons[opt.code] = btn
            langRow.addView(btn)
        }
        langScroll.addView(langRow)
        langCard.addView(langScroll)

        // Built-in Live Test Card
        val testCard = makeCard(petRoot, t("card_test"))
        val normalInput = EditText(this).apply {
            hint = t("hint_normal")
            setHintTextColor(0xFF6B7791.toInt())
            setTextColor(0xFFF4F6FA.toInt())
            textSize = 13.5f
            background = roundedBg(0xFF0D111A.toInt(), 12, 0x2EFFFFFF, 1)
            setPadding(dp(12), dp(11), dp(12), dp(11))
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    inAppPrivacyActive = false
                    KongdaoEventBus.postPrivacyChanged(false)
                    if (count == 0 && before > 0) {
                        KongdaoEventBus.postTypingBurst(1, "delete")
                    } else if (count > 0) {
                        val sinceSensor = System.currentTimeMillis() - KongdaoEventBus.lastImeSensorEmitMs
                        if (count > 3 || sinceSensor >= 135L) {
                            KongdaoEventBus.postTypingBurst(count.coerceAtMost(3), "char")
                        }
                    }
                }
                override fun afterTextChanged(s: Editable?) {}
            })
            setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus) {
                    inAppPrivacyActive = false
                    KongdaoEventBus.postPrivacyChanged(false)
                }
            }
        }
        testCard.addView(normalInput)

        val pwdInput = EditText(this).apply {
            hint = t("hint_pwd")
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setHintTextColor(0xFF6B7791.toInt())
            setTextColor(0xFFF4F6FA.toInt())
            textSize = 13.5f
            background = roundedBg(0xFF0D111A.toInt(), 12, 0x33FFD859, 1)
            setPadding(dp(12), dp(11), dp(12), dp(11))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(10) }
            setOnFocusChangeListener { _, hasFocus ->
                inAppPrivacyActive = hasFocus
                KongdaoEventBus.postPrivacyChanged(hasFocus && KongdaoPrefs.isPrivacyGuardEnabled(this@MainActivity))
            }
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (KongdaoPrefs.isPrivacyGuardEnabled(this@MainActivity)) {
                        inAppPrivacyActive = true
                        KongdaoEventBus.postPrivacyChanged(true)
                        KongdaoEventBus.postPrivacyTyping()
                    }
                }
                override fun afterTextChanged(s: Editable?) {}
            })
        }
        testCard.addView(pwdInput)

        // Tab 栏（底部两页切换）
        val tabBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(0xFF0B0E15.toInt())
            setPadding(dp(14), dp(8), dp(14), dp(10))
        }
        ViewCompat.setOnApplyWindowInsetsListener(tabBar) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(dp(14), dp(8), dp(14), dp(10) + bars.bottom + bars.left * 0)
            insets
        }
        fun styleTab(btn: TextView, on: Boolean) {
            btn.setTextColor(if (on) 0xFF0B0E15.toInt() else 0xFF9FB0CB.toInt())
            btn.background = if (on) roundedBg(0xFF7DD3FC.toInt(), 12)
            else roundedBg(0x14FFFFFF, 12, 0x22FFFFFF, 1)
        }
        val btnTabPet = TextView(this).apply {
            text = t("tab_pet")
            gravity = Gravity.CENTER
            textSize = 13.5f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(8), dp(10), dp(8), dp(10))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                .apply { setMargins(dp(4), 0, dp(4), 0) }
        }
        val btnTabSet = TextView(this).apply {
            text = t("tab_settings")
            gravity = Gravity.CENTER
            textSize = 13.5f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(8), dp(10), dp(8), dp(10))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                .apply { setMargins(dp(4), 0, dp(4), 0) }
        }
        val btnTabMore = TextView(this).apply {
            text = t("tab_more")
            gravity = Gravity.CENTER
            textSize = 13.5f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(8), dp(10), dp(8), dp(10))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                .apply { setMargins(dp(4), 0, dp(4), 0) }
        }
        tabBar.addView(btnTabPet)
        tabBar.addView(btnTabSet)
        tabBar.addView(btnTabMore)

        fun showPage(idx: Int) {
            petScroll.visibility = if (idx == 0) View.VISIBLE else View.GONE
            scroll.visibility = if (idx == 1) View.VISIBLE else View.GONE
            moreScroll.visibility = if (idx == 2) View.VISIBLE else View.GONE
            styleTab(btnTabPet, idx == 0)
            styleTab(btnTabSet, idx == 1)
            styleTab(btnTabMore, idx == 2)
            // 切换页时回到顶部，避免停在上一页残留的滚动位置
            val target = when (idx) {
                0 -> petScroll
                1 -> scroll
                else -> moreScroll
            }
            // 刚切为 VISIBLE 时布局尚未完成，单次 scrollTo 可能无效，这里多打两拍
            target.scrollTo(0, 0)
            target.post { target.scrollTo(0, 0) }
            target.postDelayed({ target.scrollTo(0, 0) }, 80)
        }
        btnTabPet.setOnClickListener { showPage(0) }
        btnTabSet.setOnClickListener { showPage(1) }
        btnTabMore.setOnClickListener { showPage(2) }
        showPage(0)

        // Footer Tip
        moreRoot.addView(TextView(this).apply {
            text = t("footer")
            gravity = Gravity.CENTER
            setTextColor(0xFF6F7B94.toInt())
            textSize = 11.5f
            setLineSpacing(dp(3).toFloat(), 1f)
            setPadding(0, dp(16), 0, dp(6))
        })

        val host = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }
        host.addView(scroll, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        host.addView(petScroll, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        host.addView(moreScroll, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))

        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF0B0E15.toInt())
        }
        outer.addView(host)
        outer.addView(tabBar)
        return outer
    }

    private fun addSubLabel(parent: LinearLayout, label: String, topMarginDp: Int = 14): TextView {
        val tv = TextView(this).apply {
            text = label
            setTextColor(0xFFE6ECF7.toInt())
            textSize = 13.5f
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(topMarginDp) }
        }
        parent.addView(tv)
        return tv
    }

    private companion object {
        const val OFFICIAL_SITE_URL = "https://kongdaokeji.top/kongdaocat/"
        const val QQ_NUMBER = "1353848171"
        const val UPDATE_JSON_URL = "https://kongdaokeji.top/kongdaocat/releases/latest.json"
    }

    private fun hasSecureSettingsPermission(): Boolean = try {
        checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
    } catch (_: Throwable) {
        false
    }

    /**
     * 直接把本服务写入系统无障碍列表。
     * 只有拿到 WRITE_SECURE_SETTINGS（通过电脑一次性 adb 授权）才可用；
     * 用于绕过 vivo/OriginOS 设置页把第三方无障碍开关回滚的问题。
     */
    private fun enableAccessibilityDirectly(showToast: Boolean): Boolean {
        if (!hasSecureSettingsPermission()) return false
        return try {
            val name = ComponentName(this, KongdaoAccessibilityService::class.java).flattenToString()
            val current = Settings.Secure.getString(
                contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: ""
            val merged = if (current.split(':').any { it.equals(name, ignoreCase = true) }) {
                current
            } else {
                if (current.isBlank()) name else "$current:$name"
            }
            Settings.Secure.putString(
                contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
                merged
            )
            Settings.Secure.putInt(contentResolver, Settings.Secure.ACCESSIBILITY_ENABLED, 1)
            if (showToast) Toast.makeText(this, t("toast_a11y_enabled"), Toast.LENGTH_SHORT).show()
            true
        } catch (_: Throwable) {
            false
        }
    }

    private fun currentVersionName(): String = try {
        packageManager.getPackageInfo(packageName, 0).versionName ?: "0"
    } catch (_: Throwable) {
        "0"
    }

    private fun openQQ(qq: String) {
        // 优先拉起 QQ 名片页（加好友）；未安装或系统拦截时退回复制号码
        val schemes = listOf(
            "mqqapi://card/show_pslcard?src_type=internal&version=1&uin=$qq&card_type=person&source=qr_link_share",
            "mqqwpa://im/chat?chat_type=wpa&uin=$qq&version=1&src_type=web"
        )
        for (s in schemes) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(s)))
                return
            } catch (_: Throwable) {
                // 继续试下一个
            }
        }
        try {
            val cm = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
            cm.setPrimaryClip(android.content.ClipData.newPlainText("QQ", qq))
            Toast.makeText(this, t("toast_qq_copied"), Toast.LENGTH_LONG).show()
        } catch (_: Throwable) {
            Toast.makeText(this, qq, Toast.LENGTH_LONG).show()
        }
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Throwable) {
            Toast.makeText(this, url, Toast.LENGTH_LONG).show()
        }
    }

    private fun makeGhostButton(text: String, onClick: () -> Unit): TextView =
        TextView(this).apply {
            this.text = text
            setTextColor(0xFF7DD3FC.toInt())
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(dp(14), dp(9), dp(14), dp(9))
            background = roundedBg(0x1A38BDF8, 12, 0x6638BDF8, 1)
            isClickable = true
            setOnClickListener { onClick() }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { rightMargin = dp(10) }
        }

    private fun compareVersion(a: String, b: String): Int {
        val pa = a.split('.')
        val pb = b.split('.')
        for (i in 0 until maxOf(pa.size, pb.size)) {
            val x = pa.getOrNull(i)?.toIntOrNull() ?: 0
            val y = pb.getOrNull(i)?.toIntOrNull() ?: 0
            if (x != y) return if (x > y) 1 else -1
        }
        return 0
    }

    private fun checkForUpdates() {
        Toast.makeText(this, t("toast_checking"), Toast.LENGTH_SHORT).show()
        Thread {
            var error: String? = null
            var newer: String? = null
            var dlUrl: String? = null
            try {
                val url = java.net.URL("$UPDATE_JSON_URL?t=${System.currentTimeMillis()}")
                val conn = url.openConnection() as java.net.HttpURLConnection
                conn.connectTimeout = 8000
                conn.readTimeout = 12000
                conn.setRequestProperty("Cache-Control", "no-cache")
                conn.setRequestProperty("User-Agent", "KongdaoCat/" + currentVersionName())
                val text = conn.inputStream.bufferedReader().use { it.readText() }
                conn.disconnect()
                val root = JSONObject(text)
                val tag = root.optString("tag_name").trim().trimStart('v', 'V')
                val cur = currentVersionName()
                if (tag.isNotEmpty() && compareVersion(tag, cur) > 0) {
                    newer = tag
                    val arr = root.optJSONArray("assets")
                    if (arr != null) {
                        for (i in 0 until arr.length()) {
                            val a = arr.getJSONObject(i)
                            if (a.optString("name").endsWith("-android.apk")) {
                                dlUrl = a.optString("browser_download_url")
                                break
                            }
                        }
                    }
                }
            } catch (_: Throwable) {
                error = t("toast_update_failed")
            }
            val fNewer = newer
            val fUrl = dlUrl
            val fErr = error
            runOnUiThread {
                when {
                    fErr != null -> Toast.makeText(this, fErr, Toast.LENGTH_LONG).show()
                    fNewer != null -> showUpdateDialog(fNewer, fUrl)
                    else -> Toast.makeText(this, t("toast_latest"), Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun showUpdateDialog(newVer: String, url: String?) {
        val body = t("dlg_update_body")
            .replace("%1\$s", newVer)
            .replace("%2\$s", currentVersionName())
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(t("btn_check_update"))
            .setMessage(body)
            .setPositiveButton(t("btn_download")) { _, _ -> openUrl(url ?: OFFICIAL_SITE_URL) }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun makeCard(parent: LinearLayout, title: String): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(0xFF141926.toInt(), 18, 0x22FFFFFF, 1)
            setPadding(dp(15), dp(14), dp(15), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(14) }
        }
        card.addView(TextView(this).apply {
            text = title
            setTextColor(0xFF9FB0CB.toInt())
            textSize = 12.5f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 0, 0, dp(10))
        })
        parent.addView(card)
        return card
    }

    private fun addDivider(parent: LinearLayout) {
        parent.addView(View(this).apply {
            setBackgroundColor(0x18FFFFFF)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)).apply {
                topMargin = dp(10)
                bottomMargin = dp(10)
            }
        })
    }

    private fun addPermissionRow(
        parent: LinearLayout,
        title: String,
        desc: String,
        btnText: String,
        onClick: () -> Unit
    ): Pair<TextView, TextView> {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                rightMargin = dp(10)
            }
        }
        val titleRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        titleRow.addView(TextView(this).apply {
            text = title
            setTextColor(0xFFF4F6FA.toInt())
            textSize = 14.5f
            typeface = Typeface.DEFAULT_BOLD
        })
        val badge = TextView(this).apply {
            text = t("badge_disabled")
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(7), dp(2), dp(7), dp(2))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { leftMargin = dp(8) }
        }
        titleRow.addView(badge)
        col.addView(titleRow)
        col.addView(TextView(this).apply {
            text = desc
            setTextColor(0xFF8C9AB3.toInt())
            textSize = 12f
            setPadding(0, dp(3), 0, 0)
        })
        row.addView(col)

        val btn = TextView(this).apply {
            text = btnText
            textSize = 12.5f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(12), dp(7), dp(12), dp(7))
            setOnClickListener { onClick() }
        }
        row.addView(btn)
        parent.addView(row)
        return badge to btn
    }

    private fun makeSegButton(label: String, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            text = label
            gravity = Gravity.CENTER
            textSize = 12.5f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(6), dp(9), dp(6), dp(9))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(dp(2), 0, dp(2), 0)
            }
            setOnClickListener { onClick() }
        }
    }

    private fun addSwitchRow(
        parent: LinearLayout,
        title: String,
        desc: String,
        onToggle: (Boolean) -> Unit
    ): SwitchCompat {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                rightMargin = dp(10)
            }
        }
        col.addView(TextView(this).apply {
            text = title
            setTextColor(0xFFF0F4FA.toInt())
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
        })
        col.addView(TextView(this).apply {
            text = desc
            setTextColor(0xFF8795AE.toInt())
            textSize = 11.5f
            setPadding(0, dp(2), 0, 0)
        })
        row.addView(col)

        val sw = SwitchCompat(this).apply {
            setOnCheckedChangeListener { _, isChecked ->
                if (!updatingUi) onToggle(isChecked)
            }
        }
        row.addView(sw)
        parent.addView(row)
        return sw
    }

    private fun onClickMainToggle() {
        val running = KongdaoEventBus.overlayRunning.get()
        val canDraw = Settings.canDrawOverlays(this)
        if (running) {
            KongdaoOverlayService.stop(this)
            refreshAllUi()
            return
        }
        if (!canDraw) {
            Toast.makeText(this, t("toast_need_overlay"), Toast.LENGTH_SHORT).show()
            startActivity(
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
            )
            return
        }
        KongdaoOverlayService.start(this)
        refreshAllUi()
    }

    private fun refreshAllUi() {
        updatingUi = true
        try {
            val hasOverlay = Settings.canDrawOverlays(this)
            val hasA11y = isAccessibilityEnabled()
            val running = KongdaoEventBus.overlayRunning.get()

            if (hasOverlay) {
                overlayStatusBadge.text = t("badge_enabled")
                overlayStatusBadge.setTextColor(0xFF0B0E15.toInt())
                overlayStatusBadge.background = roundedBg(0xFFC8F538.toInt(), 99)
                overlayPermBtn.text = t("btn_ready")
                overlayPermBtn.setTextColor(0xFF9AA8C0.toInt())
                overlayPermBtn.background = roundedBg(0x18FFFFFF, 10)
            } else {
                overlayStatusBadge.text = t("badge_required")
                overlayStatusBadge.setTextColor(0xFFFFD859.toInt())
                overlayStatusBadge.background = roundedBg(0x26FFD859, 99)
                overlayPermBtn.text = t("btn_enable")
                overlayPermBtn.setTextColor(0xFF0B0E15.toInt())
                overlayPermBtn.background = roundedBg(0xFFC8F538.toInt(), 10)
            }

            if (hasA11y) {
                a11yStatusBadge.text = t("badge_enabled")
                a11yStatusBadge.setTextColor(0xFF0B0E15.toInt())
                a11yStatusBadge.background = roundedBg(0xFF5CC8FF.toInt(), 99)
                a11yPermBtn.text = t("btn_ready")
                a11yPermBtn.setTextColor(0xFF9AA8C0.toInt())
                a11yPermBtn.background = roundedBg(0x18FFFFFF, 10)
            } else {
                a11yStatusBadge.text = t("badge_disabled")
                a11yStatusBadge.setTextColor(0xFF9AA8C0.toInt())
                a11yStatusBadge.background = roundedBg(0x1AFFFFFF, 99)
                a11yPermBtn.text = t("btn_enable")
                a11yPermBtn.setTextColor(0xFF0B0E15.toInt())
                a11yPermBtn.background = roundedBg(0xFF5CC8FF.toInt(), 10)
            }

            if (running) {
                mainToggleBtn.text = t("btn_stop")
                mainToggleBtn.setTextColor(0xFFFF9696.toInt())
                mainToggleBtn.background = roundedBg(0x2BFF5C5C, 16, 0x66FF5C5C, 1)
            } else {
                mainToggleBtn.text = t("btn_start")
                mainToggleBtn.setTextColor(0xFF0B0E15.toInt())
                mainToggleBtn.background = roundedBg(0xFFC8F538.toInt(), 16)
            }

            val curBreed = KongdaoPrefs.getBreed(this)
            if (curBreed == "dafeiyu" && previewTreatActive) {
                stopPreviewTreat()
            }
            KongdaoPrefs.SKINS.forEach { skin ->
                val tv = skinButtons[skin.id] ?: return@forEach
                if (skin.id == curBreed) {
                    tv.setTextColor(0xFF0B0E15.toInt())
                    tv.background = roundedBg(skin.accentHex, 12)
                } else {
                    tv.setTextColor(0xFFDCE4F2.toInt())
                    tv.background = roundedBg(0x14FFFFFF, 12, 0x22FFFFFF, 1)
                }
            }

            val curRender = KongdaoPrefs.getRenderMode(this)
            styleSeg(btnRender3d, curRender == "3d")
            val curKbd = KongdaoPrefs.getKeyboardMode(this)
            styleSeg(btnKbdQwerty, curKbd == "qwerty")
            styleSeg(btnKbdT9, curKbd == "t9")
            styleSeg(btnRender3dFlat, curRender == "3d-flat")
            styleSeg(btnRender2d, curRender == "2d")

            val curCollar = KongdaoPrefs.getCollarColor(this)
            val collarAllowed = curBreed != "dafeiyu"
            collarLabelView.visibility = if (collarAllowed) View.VISIBLE else View.GONE
            collarRowView.visibility = if (collarAllowed) View.VISIBLE else View.GONE
            collarButtons.forEach { (id, tv) -> styleSeg(tv, id == curCollar) }
            nameTagContainer.visibility = if (collarAllowed && curCollar != "none") View.VISIBLE else View.GONE
            val showNameTag = !KongdaoPrefs.isNameTagHidden(this, curBreed)
            if (swNameTag.isChecked != showNameTag) {
                swNameTag.isChecked = showNameTag
            }

            val curTreat = KongdaoPrefs.getTreatFlavor(this)
            treatFlavorButtons.forEach { (flavor, tv) -> styleSeg(tv, flavor == curTreat) }
            refreshTreatUi()

            val curLayout = KongdaoPrefs.getLayout(this)
            styleSeg(btnLayout65, curLayout == "65")
            styleSeg(btnLayout98, curLayout == "98")
            styleSeg(btnLayout108, curLayout == "108")
            styleSeg(btnLayoutMac, curLayout == "macbook")

            val isViewer = KongdaoPrefs.getOrientation(this) == "viewer"
            styleSeg(btnOrientCat, !isViewer)
            styleSeg(btnOrientViewer, isViewer)

            val tailMode = KongdaoPrefs.getTailKeyMode(this)
            styleSeg(btnTailSmart, tailMode == "smart")
            styleSeg(btnTailEdge, tailMode == "edge")
            styleSeg(btnTailOff, tailMode == "off")

            val gpMode = KongdaoPrefs.getGamepadMode(this)
            styleSeg(btnGpAuto, gpMode == "auto")
            styleSeg(btnGpOn, gpMode == "on")
            styleSeg(btnGpOff, gpMode == "off")

            val curLang = KongdaoPrefs.getLanguage(this)
            langButtons.forEach { (code, tv) ->
                if (code == curLang) {
                    tv.setTextColor(0xFF0B0E15.toInt())
                    tv.background = roundedBg(0xFFC8F538.toInt(), 10)
                } else {
                    tv.setTextColor(0xFFD1DAEB.toInt())
                    tv.background = roundedBg(0x14FFFFFF, 10)
                }
            }

            val pct = (KongdaoPrefs.getScale(this) * 100).roundToInt()
            scaleValueText.text = "$pct%"
            if (scaleSeekBar.progress != pct - 35) {
                scaleSeekBar.progress = (pct - 35).coerceIn(0, 105)
            }

            val opacityPct = (KongdaoPrefs.getOpacity(this) * 100).roundToInt().coerceIn(20, 100)
            opacityValueText.text = "$opacityPct%"
            if (opacitySeekBar.progress != opacityPct - 20) {
                opacitySeekBar.progress = (opacityPct - 20).coerceIn(0, 80)
            }

            if (swHandover.isChecked != KongdaoPrefs.isLaoWuHandoverEnabled(this)) {
                swHandover.isChecked = KongdaoPrefs.isLaoWuHandoverEnabled(this)
            }
            if (swTouchThrough.isChecked != KongdaoPrefs.isTouchThroughLocked(this)) {
                swTouchThrough.isChecked = KongdaoPrefs.isTouchThroughLocked(this)
            }
            if (swPrivacy.isChecked != KongdaoPrefs.isPrivacyGuardEnabled(this)) {
                swPrivacy.isChecked = KongdaoPrefs.isPrivacyGuardEnabled(this)
            }
            if (swBubbles.isChecked != KongdaoPrefs.isShowKeyBubbles(this)) {
                swBubbles.isChecked = KongdaoPrefs.isShowKeyBubbles(this)
            }
            if (swShowMouse.isChecked != KongdaoPrefs.isShowMouse(this)) {
                swShowMouse.isChecked = KongdaoPrefs.isShowMouse(this)
            }
            if (swSound.isChecked != KongdaoPrefs.isSoundEnabled(this)) {
                swSound.isChecked = KongdaoPrefs.isSoundEnabled(this)
            }
            if (swTypingSound.isChecked != KongdaoPrefs.isTypingSoundEnabled(this)) {
                swTypingSound.isChecked = KongdaoPrefs.isTypingSoundEnabled(this)
            }
            if (swHeadphones.isChecked != KongdaoPrefs.isHeadphonesEnabled(this)) {
                swHeadphones.isChecked = KongdaoPrefs.isHeadphonesEnabled(this)
            }
            if (swTablet.isChecked != KongdaoPrefs.isTabletEnabled(this)) {
                swTablet.isChecked = KongdaoPrefs.isTabletEnabled(this)
            }
            val fpsEco = KongdaoPrefs.getFpsCap(this) == 30
            if (swFpsEco.isChecked != fpsEco) {
                swFpsEco.isChecked = fpsEco
            }
        } finally {
            updatingUi = false
        }

        syncPreviewJs()
    }

    private fun styleSeg(tv: TextView, active: Boolean) {
        if (active) {
            tv.setTextColor(0xFF0B0E15.toInt())
            tv.background = roundedBg(0xFFC8F538.toInt(), 10)
        } else {
            tv.setTextColor(0xFFD1DAEB.toInt())
            tv.background = roundedBg(0x14FFFFFF, 10)
        }
    }

    private fun evalPreviewJs(script: String) {
        if (!previewReady) return
        previewWebView?.evaluateJavascript(script, null)
    }

    private fun syncPreviewJs() {
        val json = KongdaoPrefs.toJsJson(
            this,
            privacyActive = inAppPrivacyActive || KongdaoEventBus.privacyActive.get(),
            audioMuted = KongdaoEventBus.overlayRunning.get()
        )
        val escaped = JSONObject.quote(json)
        evalPreviewJs("window.KongdaoAndroid && window.KongdaoAndroid.setSettings($escaped);")
    }

    override fun onTypingBurst(count: Int, kind: String, vk: Int) {
        val safeKind = JSONObject.quote(kind)
        evalPreviewJs("window.KongdaoAndroid && window.KongdaoAndroid.onTypingBurst($count, $safeKind, $vk);")
    }

    override fun onHardwareKey(vk: Int, isDown: Boolean, repeat: Boolean) {
        if (isDown) {
            evalPreviewJs("window.KongdaoAndroid && window.KongdaoAndroid.onKeyDown($vk, $repeat);")
        } else {
            evalPreviewJs("window.KongdaoAndroid && window.KongdaoAndroid.onKeyUp($vk);")
        }
    }

    override fun onGamepadState(json: String) {
        val escaped = JSONObject.quote(json)
        evalPreviewJs("window.KongdaoAndroid && window.KongdaoAndroid.onGamepadState($escaped);")
    }

    override fun onPrivacyChanged(active: Boolean) {
        val effective = active && KongdaoPrefs.isPrivacyGuardEnabled(this)
        if (effective && previewTreatActive) {
            stopPreviewTreat()
        }
        evalPreviewJs("window.KongdaoAndroid && window.KongdaoAndroid.setPrivacyMode($effective);")
    }

    override fun onPrivacyTyping() {
        if (KongdaoPrefs.isPrivacyGuardEnabled(this)) {
            evalPreviewJs("window.KongdaoAndroid && window.KongdaoAndroid.onPrivacyTyping();")
        }
    }

    override fun onSettingsChanged() {
        refreshAllUi()
    }

    override fun onOverlayStateChanged(running: Boolean) {
        refreshAllUi()
    }
}
