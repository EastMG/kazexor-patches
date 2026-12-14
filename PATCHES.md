# Patches

> Generated from `patches-list.json` — **v1.148.0-dev.5** (`dev`) · **1216 patches** across **20 apps** · back to [README](README.md)

---

## 1.1.1.1 WARP (com.cloudflare.onedotonedotonedotone)

<img src="https://publicmetadata.co.uk/com.cloudflare.onedotonedotonedotone" width="48" height="48" alt="">

**Supported versions:** `6.38.12`

| Patch | Details |
|---|---|
| **WARP Command Hub &amp; Instant Launch** | Adds an in-app Command Hub (IP/DNS Trace, WireGuard/MASQUE, WarpSettings &amp; Local Domain shortcuts, floating pill default OFF), trims SplashActivity launch animations, and hides WARP+/Zero Trust upsell banners. |
| **WARP Custom App Label &amp; Update Lock** | Customizes the home screen display name and locks android:versionCode to 2147483647 so Google Play Store does not overwrite your patched build. |
| **WARP Side-by-Side Clone Package** | Renames the package and authorities so you can install a second independent 1.1.1.1 WARP instance beside the stock app. |
| **WARP Unlimited UI &amp; Pure OLED Studio** | Enables an opt-in local WARP+ Unlimited interface mode (UI preview only; server quota unchanged), paired with Pure Black OLED Canvas, Bedtime Warm Dimmer, 120Hz Refresh Rate, and Keep Screen Awake. |
| **WARP Zero-Telemetry &amp; TLS Security Shield** | Blocks FirebaseAnalytics background telemetry and adds an opt-in OkHttp CertificatePinner bypass for local proxy inspection, plus live switches for Link Sanitizer, Anti-Phishing, Biometric Lock, Recents Privacy Veil, and Flip-to-Hide Panic. |

---

## Booking (com.booking)

<img src="https://publicmetadata.co.uk/com.booking" width="48" height="48" alt="">

**Supported versions:** `71.8`

| Patch | Details |
|---|---|
| **Booking 1-Tap Hotel Address Copy Helper** | Makes property addresses easy to copy straight into Google Maps, Waze, or Grab. [Toggle in Settings: Live] |
| **Booking Anti-Phishing &amp; Punycode Guard** | Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Booking. [Toggle in Settings: Live] |
| **Booking App Rating &amp; Feedback Nag Silencer** | Suppresses repetitive app rating and survey prompts after browsing. [Toggle in Settings: Live] |
| **Booking Attractions &amp; Bundle Tab Noise Filter** | Hides extra attractions and bundle upsell shelves so hotel search stays clean. [Toggle in Settings: Live] |
| **Booking Aurora Control Hub** | Installs the exclusive Aurora v6.0 Control Hub inside Booking Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating. |
| **Booking Bedtime Warm Dimmer** | Applies an adjustable warm night screen overlay inside Booking to reduce eye strain. [Toggle in Settings: Live] |
| **Booking Biometric Vault App Lock** | Protects Booking behind an API 29+ BiometricPrompt &amp; device PIN curtain with fail-closed FLAG_SECURE protection. [Toggle in Settings: Live] |
| **Booking Check-In Screen-Awake &amp; Copy Guard** | Keeps booking confirmation details awake and readable at hotel reception desks. [Toggle in Settings: Live] |
| **Booking Checkout Accidental-Back Protection** | Protects multi-step booking checkout forms from accidental Back exits. [Toggle in Settings: Live] |
| **Booking Clean Hotel Share Link Sanitizer** | Strips long aid, label, and sid tracking parameters from shared property URLs. [Toggle in Settings: Live] |
| **Booking Custom Launcher Label** | Changes Booking's launcher display name to a custom label. |
| **Booking Double-Back Exit Confirmation** | Requires pressing Back twice within 2 seconds to prevent accidental exits in Booking. [Toggle in Settings: Live] |
| **Booking Flights &amp; Rental Car Top Chip Declutter** | Trims extra vertical service chips so hotel search takes center stage. [Toggle in Settings: Live] |
| **Booking Flip-to-Hide Panic Shield** | Placing your phone face-down instantly covers Booking with an opaque black privacy veil. [Toggle in Settings: Live] |
| **Booking Free-Cancellation Clarity Guard** | Keeps policy and cancellation terms readable without overlapping promo banners. [Toggle in Settings: Live] |
| **Booking Genius &amp; Car/Taxi Cross-Sell Declutter** | Removes Genius onboarding banners and airport taxi/car rental cross-sell cards. [Toggle in Settings: Live] |
| **Booking High Refresh Rate Unlocker** | Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Booking. [Toggle in Settings: Live] |
| **Booking High-Contrast Check-In Date Clarity** | Improves date readability on dark OLED themes when booking trips quickly. [Toggle in Settings: Live] |
| **Booking Inline Search Promo Banner Cleaner** | Clears promotional info banners inserted between hotel search results. [Toggle in Settings: Live] |
| **Booking Keep Screen Awake Guard** | Prevents the display from sleeping while actively using Booking. [Toggle in Settings: Live] |
| **Booking Last-Chance &amp; Price-Drop Nag Silencer** | Suppresses high-pressure price-drop notification opt-in banners. [Toggle in Settings: Live] |
| **Booking OLED Pure Black Canvas** | Applies a true #000000 pure black canvas and system bars in dark mode on Booking. [Toggle in Settings: Live] |
| **Booking Offline Confirmation Privacy Vault** | Secures itinerary and booking code views behind Biometric Lock &amp; FLAG_SECURE. [Toggle in Settings: Live] |
| **Booking Play Store Update Shield** | Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Booking. |
| **Booking Price-Match &amp; Loyalty Popup Hider** | Clears promotional loyalty-tier and price-match popups over hotel listings. [Toggle in Settings: Live] |
| **Booking Recently Viewed Hotels Privacy Hider** | Hides recently viewed accommodation cards from the home screen for privacy. [Toggle in Settings: Live] |
| **Booking Recents &amp; Screenshot Privacy Veil** | Applies FLAG_SECURE to blank Booking previews in Android Recents and prevent unauthorized screen capture. [Toggle in Settings: Live] |
| **Booking Screenshot Detector Silencer** | Hooks com.booking.debug.screenshot.ScreenshotDetector.start() to stop screenshot reporting. [Toggle in Settings: Live] |
| **Booking Side-by-Side Clone Package** | Renames package &amp; authorities to com.booking.x0r ('Booking X0R') so you can install alongside stock Booking. |
| **Booking Sign-In Secret Deals Sticky Footer Hider** | Removes the sticky Sign-In for Secret Deals bar blocking filter controls. [Toggle in Settings: Live] |
| **Booking Smooth Search List Scroll Ergonomics** | Keeps rapid scrolling through large hotel lists responsive at peak refresh rate. [Toggle in Settings: Live] |
| **Booking Sponsored &amp; Preferred Partner Filter** | Filters sponsored and paid preferred-partner badges in accommodation search. [Toggle in Settings: Live] |
| **Booking Telemetry &amp; Analytics Shield** | Suppresses background advertising-ID and analytics telemetry signals in Booking. [Toggle in Settings: Live] |
| **Booking Total-Price-First Focus Guard** | Keeps comparison screens clean and awake so taxes and hidden fees stay clear. [Toggle in Settings: Live] |
| **Booking Tracking Link Sanitizer** | Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Booking. [Toggle in Settings: Live] |
| **Booking Travel Promo &amp; Ad Declutter** | Hides sponsored travel banners and intrusive promotional cards during search. [Toggle in Settings: Live] |
| **Booking Travel-Credit &amp; Survey Popup Silencer** | Blocks distracting survey sheets while inspecting room photos and reviews. [Toggle in Settings: Live] |
| **Booking Urgency &amp; Scarcity Dark-Pattern Hider** | Hides artificial scarcity badges like Only 1 room left and people viewing now. [Toggle in Settings: Live] |

---

## CapCut (com.lemon.lvoverseas)

<img src="https://publicmetadata.co.uk/com.lemon.lvoverseas" width="48" height="48" alt="">

**Supported versions:** `20.5.0`

| Patch | Details |
|---|---|
| **CapCut 4K Export Battery &amp; Thermal Monitor** | Passively monitors device temperature during long 4K renders to prevent thermal drops. [Toggle in Settings: Live] |
| **CapCut Audio Preview Peak &amp; Clipping Guard** | Maintains balanced timeline preview loudness when layering multiple audio tracks. [Toggle in Settings: Live] |
| **CapCut Audio Preview Volume Ceiling** | Caps sudden timeline audio preview volume spikes to protect your ears during editing. [Toggle in Settings: Live] |
| **CapCut Aurora Control Hub** | Installs the exclusive Aurora v6.0 Control Hub inside CapCut Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating. |
| **CapCut Auto Viral Sound Suggestion Hider** | Stops viral sound and effect recommendation popups when importing new clips. [Toggle in Settings: Live] |
| **CapCut Biometric Project Vault Lock** | Protects confidential video drafts behind an API 29+ BiometricPrompt &amp; device PIN curtain with fail-closed FLAG_SECURE protection (immune to Safe Mode). [Toggle in Settings: Live] |
| **CapCut Caption Style Upsell Label Hider** | Declutters the caption styling bar by hiding paid template upsell badges. [Toggle in Settings: Live] |
| **CapCut Clean Compact Project List Focus** | Keeps the local project list tidy when managing dozens of active edits. [Toggle in Settings: Live] |
| **CapCut Clean Ending &amp; Watermark Guard** | Hooks GeneratorRemoveWatermarkConfig export/use checks to keep your editing and export workflow clutter-free. [Toggle in Settings: Live] |
| **CapCut Clean Fullscreen Preview Auto-Dim** | Keeps fullscreen timeline playback unobstructed for distraction-free review. [Toggle in Settings: Live] |
| **CapCut Clear Draft Thumbnail Focus** | Improves visual clarity across the draft gallery so similar edits stand out. [Toggle in Settings: Live] |
| **CapCut Cloud Draft Upload Nag Silencer** | Hides repetitive cloud storage full and draft upload upsell banners. [Toggle in Settings: Live] |
| **CapCut Commerce &amp; Stock Store Upsell Hider** | Removes CapCut Commerce, Business, and paid stock store banners from the workspace. [Toggle in Settings: Live] |
| **CapCut Custom Channel Watermark Guide** | Displays an opt-in corner placement guide for consistent personal channel branding. [Toggle in Settings: Live] |
| **CapCut Custom Launcher Label** | Changes CapCut's launcher display name to a custom label. |
| **CapCut Default Ending Clip Auto-Skip** | Suppresses default outro ending clip reminders inside new project timelines. [Toggle in Settings: Live] |
| **CapCut Double-Back Exit Protection** | Requires pressing Back twice within 2 seconds to prevent accidental exits while editing. [Toggle in Settings: Live] |
| **CapCut Export Completion Haptic &amp; Toast** | Triggers subtle haptic feedback when returning from long video export sessions. [Toggle in Settings: Live] |
| **CapCut Flip-to-Hide Privacy Curtain** | Placing your phone face-down instantly covers confidential active edits with an opaque black curtain. [Toggle in Settings: Live] |
| **CapCut Floating AI Effect &amp; Auto-Cut Chip Hider** | Clears floating Try AI Effect and Auto-Cut prompt chips from the editing workspace. [Toggle in Settings: Live] |
| **CapCut Focus Session Timer** | Shows a gentle eye-break reminder during long video editing marathons. [Toggle in Settings: Live] |
| **CapCut Fullscreen Watermark Filter Suppressor** | Structurally hooks PainterLayerImpl WaterMarkConfig application to suppress intrusive watermark filters. [Toggle in Settings: Live] |
| **CapCut High Refresh Rate Timeline** | Requests the highest display refresh rate (90/120/144Hz) for ultra-smooth timeline scrubbing and preview playback. [Toggle in Settings: Live] |
| **CapCut Hot-Start Splash Ad Skipper** | Immediately finishes HotStartSplashAdActivity so CapCut opens straight to your projects without splash ads. [Toggle in Settings: Live] |
| **CapCut Keep Screen Awake During Export** | Keeps the screen awake during long 4K/60fps renders so exports never stall in the background. [Toggle in Settings: Live] |
| **CapCut Keyframe &amp; Onboarding Tooltip Silencer** | Hides repetitive keyframe and beat-sync tutorial bubbles after updates. [Toggle in Settings: Live] |
| **CapCut Link Tracking &amp; Phishing Guard** | Strips utm_*, tt_*, and share_id tracking params from shared template links and flags Punycode/raw-IP phishing URLs offline. [Toggle in Settings: Live] |
| **CapCut Local Project Draft Backup Utility** | Provides safe local project draft backup &amp; export helpers to Download/CapCutBackup. [Toggle in Settings: Live] |
| **CapCut Long Audio Extraction Stability Guard** | Maintains steady screen-awake focus during long audio-only extractions. [Toggle in Settings: Live] |
| **CapCut Multi-Aspect Ratio Framing Guide** | Adds a clean framing guide reference for YouTube, TikTok, and Instagram exports. [Toggle in Settings: Live] |
| **CapCut Night Editor Warm Dimmer** | Applies an adjustable warm night-editing screen filter overlay to reduce eye strain. [Toggle in Settings: Live] |
| **CapCut OLED Pure Black Studio** | Applies a true #000000 OLED canvas and system bars to reduce battery drain during long edits. [Toggle in Settings: Live] |
| **CapCut Platform Bitrate &amp; FPS Reference Guard** | Preserves crisp high-framerate timeline playback and export readiness for social platforms. [Toggle in Settings: Live] |
| **CapCut Play Store Update Shield** | Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched CapCut. |
| **CapCut Post-Export Screen-Off Battery Saver** | Releases keep-awake comfort once you leave the export screen to save overnight battery. [Toggle in Settings: Live] |
| **CapCut Recents &amp; Screen Capture Shield** | Applies FLAG_SECURE to blank unreleased client edits in Android Recents and prevent unauthorized screen capture. [Toggle in Settings: Live] |
| **CapCut Render Cache Auto-Pruner** | Prunes temporary render cache files on exit while keeping every project draft intact. [Toggle in Settings: Live] |
| **CapCut Safe-Zone Framing Grid Overlay** | Displays an opt-in rule-of-thirds and TikTok/Reels 9:16 safe-zone guide overlay inside the editor so captions never get covered by UI buttons. [Toggle in Settings: Live] |
| **CapCut Side-by-Side Clone Package** | Renames package &amp; authorities to com.lemon.lvoverseas.x0r ('CapCut X0R') so you can install alongside stock CapCut. |
| **CapCut Storage &amp; Draft Cache Cleaner** | Safely cleans temporary cache files on launch while strictly preserving all user video project drafts. [Toggle in Settings: Live] |
| **CapCut Telemetry &amp; Analytics Firewall** | Suppresses background analytics telemetry beacons and strips tracking flags from shared links. [Toggle in Settings: Live] |
| **CapCut Template &amp; Upsell Banner Declutter** | Hides intrusive promotional popups and upsell banners across the CapCut studio workspace. [Toggle in Settings: Live] |
| **CapCut Template Preview Auto-Mute** | Keeps template browser previews quiet so loud music does not blast unexpectedly. [Toggle in Settings: Live] |
| **CapCut Timeline Precision &amp; Landscape Lock** | Enhances long timeline editing with high-refresh landscape stability. [Toggle in Settings: Live] |
| **CapCut Timeline Scrubbing Haptic Spam Guard** | Prevents repetitive haptic ticks during long timeline scrubbing to save battery. [Toggle in Settings: Live] |

---

## Duolingo (com.duolingo)

<img src="https://publicmetadata.co.uk/com.duolingo" width="48" height="48" alt="">

**Supported versions:** `6.108.3`

| Patch | Details |
|---|---|
| **Duolingo Active Typing &amp; Keyboard Study Guard** | Supports distraction-free keyboard typing drills with steady screen focus. [Toggle in Settings: Live] |
| **Duolingo Adjust Attribution Telemetry Blocker** | Suppresses Adjust attribution tracking activity overhead during study sessions. [Toggle in Settings: Live] |
| **Duolingo Anti-Phishing &amp; Punycode Guard** | Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Duolingo. [Toggle in Settings: Live] |
| **Duolingo Aurora Control Hub** | Installs the exclusive Aurora v6.0 Control Hub inside Duolingo Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating. |
| **Duolingo Bedtime Warm Dimmer** | Applies an adjustable warm night screen overlay inside Duolingo to reduce eye strain. [Toggle in Settings: Live] |
| **Duolingo Biometric Vault App Lock** | Protects Duolingo behind an API 29+ BiometricPrompt &amp; device PIN curtain with fail-closed FLAG_SECURE protection. [Toggle in Settings: Live] |
| **Duolingo Calm Unhurried Practice Mode** | Supports focused, low-stress study sessions without visual distraction. [Toggle in Settings: Live] |
| **Duolingo Compact Answer-Card Ergonomics** | Keeps question cards crisp and responsive across compact phone displays. [Toggle in Settings: Live] |
| **Duolingo Custom Launcher Label** | Changes Duolingo's launcher display name to a custom label. |
| **Duolingo Double-Back Exit Confirmation** | Requires pressing Back twice within 2 seconds to prevent accidental exits in Duolingo. [Toggle in Settings: Live] |
| **Duolingo Family Plan &amp; Invite Friends Banner Hider** | Removes repetitive Family Plan and referral banners from the learning path. [Toggle in Settings: Live] |
| **Duolingo Flip-to-Hide Panic Shield** | Placing your phone face-down instantly covers Duolingo with an opaque black privacy veil. [Toggle in Settings: Live] |
| **Duolingo Focus Study Zen Mode** | Hides distracting League leaderboards, Friend Quests, and Shop upsell banners. [Toggle in Settings: Live] |
| **Duolingo Friend Clash &amp; Feed Tab Declutter** | Keeps bottom navigation focused on core language lessons without social noise. [Toggle in Settings: Live] |
| **Duolingo Gems Shop &amp; Streak Society Declutter** | Cleans up gamified shop promos and streak-society upsells for pure learning. [Toggle in Settings: Live] |
| **Duolingo Guidebook &amp; Grammar Screen-Awake Guard** | Prevents screen timeout while reading unit grammar notes and vocabulary lists. [Toggle in Settings: Live] |
| **Duolingo High Refresh Rate Unlocker** | Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Duolingo. [Toggle in Settings: Live] |
| **Duolingo High-Contrast Foreign Script Readability** | Improves character legibility for Japanese, Korean, Chinese, and Arabic lessons. [Toggle in Settings: Live] |
| **Duolingo Keep Screen Awake Guard** | Prevents the display from sleeping while actively using Duolingo. [Toggle in Settings: Live] |
| **Duolingo Listening Replay &amp; Clarity Guard** | Keeps listening exercises clear with balanced headphone volume protection. [Toggle in Settings: Live] |
| **Duolingo Listening Volume Ceiling Guard** | Caps sudden audio volume spikes during listening exercises on headphones. [Toggle in Settings: Live] |
| **Duolingo Night Victory Fanfare Volume Guard** | Prevents loud celebration jingles from startling you during late-night study. [Toggle in Settings: Live] |
| **Duolingo Night-Study OLED &amp; Warm Dimmer Sync** | Pairs pure black OLED canvas with warm eye-care dimming for evening lessons. [Toggle in Settings: Live] |
| **Duolingo OLED Pure Black Canvas** | Applies a true #000000 pure black canvas and system bars in dark mode on Duolingo. [Toggle in Settings: Live] |
| **Duolingo Pangle Video Ad Blocker** | Hooks Pangle TTAdActivity and TTFullScreenVideoActivity to skip post-lesson video ad interruptions. [Toggle in Settings: Live] |
| **Duolingo Path Chest &amp; Early Bird Popup Hider** | Clears XP Ramp-Up and Early Bird chest interruption cards between lessons. [Toggle in Settings: Live] |
| **Duolingo Play Store Update Shield** | Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Duolingo. |
| **Duolingo Post-Lesson Super &amp; Max Nag Hider** | Hides Super Duolingo and Max promotional cards after finishing lessons. [Toggle in Settings: Live] |
| **Duolingo Public-Space Quiet Study Guard** | Supports quiet listening and typing sessions without loud speaker surprises. [Toggle in Settings: Live] |
| **Duolingo Quiet Daily-Goal &amp; Freeze Nag Silencer** | Silences repetitive Streak Freeze reminder banners on launch. [Toggle in Settings: Live] |
| **Duolingo Recents &amp; Screenshot Privacy Veil** | Applies FLAG_SECURE to blank Duolingo previews in Android Recents and prevent unauthorized screen capture. [Toggle in Settings: Live] |
| **Duolingo Review-Mistakes Upsell Gate Hider** | Suppresses repetitive Super upsell cards on post-lesson mistake review prompts. [Toggle in Settings: Live] |
| **Duolingo Side-by-Side Clone Package** | Renames package &amp; authorities to com.duolingo.x0r ('Duolingo X0R') so you can install alongside stock Duolingo. |
| **Duolingo Smooth Lesson Transition &amp; Battery Saver** | Keeps lesson transitions snappy and lightweight on mid-range devices. [Toggle in Settings: Live] |
| **Duolingo Streak Wager &amp; Amulet Upsell Hider** | Hides Streak Wager and Weekend Amulet gem spending prompts. [Toggle in Settings: Live] |
| **Duolingo Study Session Pomodoro Timer** | Shows a gentle break reminder after 20 minutes of continuous language study. [Toggle in Settings: Live] |
| **Duolingo Telemetry &amp; Analytics Shield** | Suppresses background advertising-ID and analytics telemetry signals in Duolingo. [Toggle in Settings: Live] |
| **Duolingo Tracking Link Sanitizer** | Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Duolingo. [Toggle in Settings: Live] |

---

## Facebook (com.facebook.katana)

<img src="https://publicmetadata.co.uk/com.facebook.katana" width="48" height="48" alt="">

**Supported versions:** `589.0.0.100.55`

| Patch | Details |
|---|---|
| **Facebook Active Now Bar &amp; Green Dot Hider** | Hides distracting Active Now presence bars and green online indicator dots. [Toggle in Settings: Live] |
| **Facebook Anti-Phishing &amp; Punycode Guard** | Inspects outbound links offline and blocks Punycode (xn--), raw IP hosts, and bank/Meta lookalike phishing URLs. [Toggle in Settings: Live] |
| **Facebook Aurora Control Hub** | Installs the exclusive Aurora v6.0 Control Hub inside Facebook Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating. |
| **Facebook Auto-Refresh Resume Guard** | Preserves your reading scroll position when returning to Facebook from background apps. [Toggle in Settings: Live] |
| **Facebook Bedtime Warm Dimmer** | Applies an adjustable warm night-reading screen filter overlay to reduce eye strain. [Toggle in Settings: Live] |
| **Facebook Biometric Vault App Lock** | Protects Facebook behind an API 29+ BiometricPrompt &amp; device PIN curtain with fail-closed FLAG_SECURE protection (immune to Safe Mode). [Toggle in Settings: Live] |
| **Facebook Boost Post &amp; Marketplace Seller Nag Hider** | Hides repetitive Boost Post buttons and Marketplace shipping upsell cards. [Toggle in Settings: Live] |
| **Facebook Clean Outbound Domain Preview Toast** | Displays the unwrapped target domain before handing external URLs to your browser. [Toggle in Settings: Live] |
| **Facebook Comment &amp; Live Link Phishing Shield** | Protects against suspicious shortened and Punycode scam URLs posted in comments. [Toggle in Settings: Live] |
| **Facebook Comment &amp; Post Quick Copy** | Enables native text selection across comments and posts for effortless copying. [Toggle in Settings: Live] |
| **Facebook Compact Story &amp; Composer Bar Declutter** | Trims Create Room, Live, and extra composer shortcuts for a cleaner feed header. [Toggle in Settings: Live] |
| **Facebook Custom Feed Keyword Filter** | Hides feed posts containing user-configured muted keywords. [Toggle in Settings: Live] |
| **Facebook Custom Launcher Label** | Changes Facebook's launcher display name to a custom label. |
| **Facebook Default Newest Comment Sort** | Prioritizes chronological newest comments instead of filtered Most Relevant sorting. [Toggle in Settings: Live] |
| **Facebook Disable Accidental Swipe-to-Camera &amp; Reels** | Prevents accidental horizontal swipes from opening Camera or Reels unexpectedly. [Toggle in Settings: Live] |
| **Facebook Doomscroll Break Guard** | Shows a gentle focus break reminder when continuous browsing exceeds your configured threshold. [Toggle in Settings: Live] |
| **Facebook Double-Back Exit Confirmation** | Requires pressing Back twice within 2 seconds to prevent accidental app exits. [Toggle in Settings: Live] |
| **Facebook External Browser Redirect** | Bypasses Facebook's in-app BrowserLite and opens sanitized external URLs directly in your default system browser. [Toggle in Settings: Live] |
| **Facebook Flip-to-Hide Panic Shield** | Placing your phone face-down instantly triggers an opaque black privacy veil over Facebook. [Toggle in Settings: Live] |
| **Facebook Force HD Photo &amp; Upload Quality** | Prefers high-resolution photo viewing and crisp upload quality on Wi-Fi and mobile data. [Toggle in Settings: Live] |
| **Facebook High Refresh Rate Unlocker** | Requests the highest supported display refresh rate (90/120/144Hz) for smooth feed scrolling. [Toggle in Settings: Live] |
| **Facebook In-App Notification Sound &amp; Buzz Guard** | Keeps browsing quiet by reducing jarring in-app notification chimes and buzzes. [Toggle in Settings: Live] |
| **Facebook Inline Video Watch-Feed Guard** | Keeps video viewing focused in place instead of pulling you into endless Watch loops. [Toggle in Settings: Live] |
| **Facebook Keep Screen Awake Reader** | Prevents the screen from turning off while reading long posts or watching video. [Toggle in Settings: Live] |
| **Facebook Live Video Scroll Audio Mute** | Keeps live videos silent while scrolling past them in the main feed. [Toggle in Settings: Live] |
| **Facebook Low-Data Cellular Feed Ergonomics** | Helps reduce heavy background media prefetch bursts when browsing on mobile data. [Toggle in Settings: Live] |
| **Facebook Marketplace &amp; Ads Screenshot Shield** | Hooks FBMarketplaceScreenshotDetectorModule.startObserving and addListener to prevent screenshot reporting. [Toggle in Settings: Live] |
| **Facebook Memories &amp; Suggested Events Card Hider** | Hides On This Day memory cards and suggested event insertions from the top of the feed. [Toggle in Settings: Live] |
| **Facebook Meta AI Surface Purge** | Hides Meta AI search prompts, floating rings, and AI summary cards across Facebook. [Toggle in Settings: Live] |
| **Facebook Notification Badge &amp; Promo Silencer** | Suppresses red notification dots and promotional upsell banners on navigation tabs. [Toggle in Settings: Live] |
| **Facebook OLED Pure Black Canvas** | Applies a true #000000 pure black dark theme surface and system bars to save AMOLED battery. [Toggle in Settings: Live] |
| **Facebook People You May Follow Creator Hider** | Removes People You May Follow creator carousels from the timeline. [Toggle in Settings: Live] |
| **Facebook People You May Know Hider** | Hides People You May Know friend recommendation carousels in the main feed. [Toggle in Settings: Live] |
| **Facebook Play Store Update Shield** | Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Facebook. |
| **Facebook Recents &amp; Screenshot Privacy Veil** | Applies FLAG_SECURE to blank Facebook previews in Android Recents and prevent unauthorized screen capture. [Toggle in Settings: Live] |
| **Facebook Reels &amp; Stories Shelf Hider** | Hides Reels and Stories carousels inside the feed for distraction-free reading. [Toggle in Settings: Live] |
| **Facebook Reels Sponsored Overlay Cleaner** | Clears sponsored and shopping badge overlays on the lower corner of Reels playback. [Toggle in Settings: Live] |
| **Facebook Search Auto-Suggest &amp; History Cleaner** | Reduces People Also Search For prompts and keeps the search surface clutter-free. [Toggle in Settings: Live] |
| **Facebook Search Results Video Auto-Play Saver** | Prevents video previews in search results from auto-playing and causing scroll lag. [Toggle in Settings: Live] |
| **Facebook Share Link Tracking Guard** | Ensures copied and shared Facebook links stay free of fbclid and mibextid trackers. [Toggle in Settings: Live] |
| **Facebook Side-by-Side Clone Package** | Renames package &amp; authorities to com.facebook.katana.x0r ('Facebook X0R') so you can install alongside stock Facebook. |
| **Facebook Sponsored Post &amp; Ad Filter** | Automatically hides Sponsored and Paid Partnership feed cards for a cleaner timeline. [Toggle in Settings: Live] |
| **Facebook Story &amp; Comment Stealth Guard** | Minimizes seen and typing presence leaks while viewing Stories and browsing comments. [Toggle in Settings: Live] |
| **Facebook Story &amp; Reels Auto-Mute Guard** | Keeps sudden Reels and Story audio tame when scrolling in quiet environments. [Toggle in Settings: Live] |
| **Facebook Suggested Feed &amp; Groups Declutter** | Filters Suggested for you and Groups you might like algorithmic cards from the timeline. [Toggle in Settings: Live] |
| **Facebook Telemetry &amp; Beacon Shield** | Reduces background analytics telemetry and strips referral tracking flags across outbound actions. [Toggle in Settings: Live] |
| **Facebook Tracking Link Sanitizer** | Unwraps l.facebook.com link shims and strips fbclid, utm_*, and mibextid tracking parameters before opening external links. [Toggle in Settings: Live] |
| **Facebook Video Auto-Mute &amp; Volume Ceiling** | Caps sudden media volume spikes while scrolling auto-playing feed videos. [Toggle in Settings: Live] |

---

## Facebook Lite (com.facebook.lite)

<img src="https://publicmetadata.co.uk/com.facebook.lite" width="48" height="48" alt="">

**Supported versions:** `542.0.0.7.103`

| Patch | Details |
|---|---|
| **Facebook Lite Anti-Phishing Punycode Guard** | Detects xn-- Punycode homograph and lookalike phishing domains before opening external links. |
| **Facebook Lite Anti-Unsend And Recalled Message Vault** | Neutralizes msg.action.msyslite.GlobalMessageDelete inside unpacked Superpack secondary DEX files and captures visible chat messages into an offline 200-entry ring buffer viewable in Aurora Hub. |
| **Facebook Lite Aurora Control Hub** | Installs the exclusive Aurora v6.0 Settings Hub entry, dynamic launcher shortcut, and opt-in floating quick-access pill (default OFF) with Safe Mode and strictly isApplied-gated controls. |
| **Facebook Lite Auto Cache Eco Cleaner** | Automatically trims temporary cache files on background when exceeding your MB threshold and adds 1-tap cache cleanup in the Hub. |
| **Facebook Lite Badge And Promo Notif Killer** | Disables launcher badge presence, empty-app reminders, balance simulation notifications, and campaign promo receivers. |
| **Facebook Lite Biometric App Lock** | Adds a live-toggleable local PIN lock screen when returning to Facebook Lite from the background. |
| **Facebook Lite C2PA GenAI Provenance Stripper** | Reversibly neutralizes com.meta.genai.c2pa.ProvenanceSignerFactory and C2paJni inside unpacked Superpack secondary DEX files. |
| **Facebook Lite Call Confirmation Shield** | Prompts for explicit confirmation before connecting outgoing RTC voice or video calls to prevent accidental taps. |
| **Facebook Lite Cold-Start Developer Lab** | Exposes a live inspector for Facebook Lite primary_dex_features cold-start flags and Hook Health telemetry inside the Aurora Hub. |
| **Facebook Lite Custom Launcher Label** | Changes Facebook Lite's launcher display name to a custom label. |
| **Facebook Lite Custom Typography Scale** | Scales Facebook Lite font size independently (75%-140%) without changing Android system font settings. |
| **Facebook Lite Direct Creator Profile Router** | Bypasses standalone or empty creator Reels shells and routes directly to the creator's main profile. |
| **Facebook Lite Doomscroll Focus Guard** | Tracks continuous foreground browsing duration and triggers a gentle break reminder when your focus limit is reached. |
| **Facebook Lite Double-Back Exit Guard** | Requires pressing Back twice within 2 seconds to prevent accidental exits from Facebook Lite. |
| **Facebook Lite Ear Safety Volume Ceiling** | Caps media volume to a user-configured maximum percentage (35%-100%) on resume. |
| **Facebook Lite Exclusive Text Copy Studio** | Unlocks native text selection and clipboard copying across news feed posts and comment threads. |
| **Facebook Lite External Browser Redirect** | Intercepts BrowserLiteProxyActivity and FBLiteBrowserLiteActivity to open external links directly in your default browser. |
| **Facebook Lite Flip-to-Hide Panic Shield** | Detects placing your phone face-down and immediately hides Facebook Lite to Home while engaging App Lock. |
| **Facebook Lite Force SDR Anti-HDR Brightness** | Locks window color mode to SDR and prevents HDR Reels videos from spiking screen brightness at night. |
| **Facebook Lite High Refresh Rate Lock** | Requests the highest supported display refresh rate mode (90Hz/120Hz/144Hz) for fluid scrolling. |
| **Facebook Lite Keep Screen Awake** | Prevents the screen from dimming or sleeping while browsing media, Reels, or active calls. |
| **Facebook Lite Keyword Content Filter** | Filters out feed cards matching custom comma-separated keywords configured inside the Aurora Hub. |
| **Facebook Lite Link Tracking Stripper** | Unwraps l.facebook.com/l.php redirects and removes fbclid, utm_*, __cft__, and __tn__ parameters from launched URLs and clipboard links. |
| **Facebook Lite Media Downloader And Auto-Advance** | Adds an HD/SD quality video download picker (Downloads/FacebookLiteX0R/) and optional auto-advance to the next Reel. |
| **Facebook Lite Meta AI Surface Purge** | Hides Meta AI, Ask Meta AI, and Imagine prompt surfaces across Feed and Search. |
| **Facebook Lite Meta Ecosystem Coexistence** | Namespaces shared Meta signature permissions so re-signed Facebook Lite installs cleanly alongside stock Facebook, Messenger, Instagram, and WhatsApp without duplicate-permission errors. |
| **Facebook Lite Native System Font Override** | Blocks downloaded Meta fonts (Optimistic, Instagram Sans) and renders news feed posts and comments using Android's native system typeface. |
| **Facebook Lite Navigation Bar Declutter** | Hides unwanted Reels, Marketplace, or Video tabs from the navigation bar based on your live Aurora Hub configuration. |
| **Facebook Lite Night Bedtime Dimmer** | Overlays a touch-transparent dimming veil (5%-70%) for comfortable low-light reading. |
| **Facebook Lite PYMK And Suggestions Hider** | Hides People You May Know and Suggested for you shelves from the active view tree. |
| **Facebook Lite Play Store Update Shield** | Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Facebook Lite. |
| **Facebook Lite Protocol Ghost Read And Typing Shield** | Reversibly neutralizes msg.action.msyslite.MarkThreadAsRead and SendTypingIndication inside unpacked Superpack secondary DEX files before ART loads them (100% non-root, Android 14+ DCL read-only safe). |
| **Facebook Lite Protocol Impression Telemetry Shield** | Reversibly neutralizes FBLiteSafetyNoticeImpressionReportMutation and UpdateSharedLinkMetaDataMutation inside unpacked Superpack secondary DEX files. |
| **Facebook Lite Protocol Meta AI Consent Blocker** | Reversibly neutralizes FBLiteGenAINuxConsentStatusQuery and FBLiteGenAIWriteConsentMutation inside unpacked Superpack secondary DEX files. |
| **Facebook Lite Protocol PYMK And Upsell Blocker** | Reversibly neutralizes FBLitePYMKQuery and FBLiteEncryptedBackupsAutoEBUpsellQuery inside unpacked Superpack secondary DEX files. |
| **Facebook Lite Protocol Reels And Feed Ad Shield** | Reversibly neutralizes FB_FEED_ADS_DELIVERY and Reels VPV ad actions inside unpacked Superpack secondary DEX files. |
| **Facebook Lite Pure Black OLED Surface** | Applies true #000000 OLED black decor, status bar, and navigation bar colors. |
| **Facebook Lite Recents Privacy Veil** | Applies FLAG_SECURE to mask Facebook Lite previews in Android Recent Apps and prevent background screen capture. |
| **Facebook Lite Reels And Video Auto-Mute** | Mutes media volume once at session entry so Reels and autoplay videos never blare unexpectedly. |
| **Facebook Lite Reels Double-Tap Time Skip** | Double-tap the left or right half of any video or Reel to seek backward or forward by 5s/10s/15s with an on-screen HUD. |
| **Facebook Lite Screencast Reporter Guard** | Disables Facebook Lite's built-in ScreencastActivity and ScreencastService screen-recording bug-reporter components. |
| **Facebook Lite Short Video Scrubber Bar** | Overlays a compact seek bar and quick skip buttons on Reels and short videos whenever native playback controls are hidden. |
| **Facebook Lite Side-by-Side Clone Package** | Renames package &amp; authorities to com.facebook.lite.x0r ('Facebook Lite X0R') so you can install alongside stock Facebook Lite. |
| **Facebook Lite Sponsored Surface Filter** | Live-toggleable view-tree filter that hides Sponsored, Paid partnership, and Promoted cards. |
| **Facebook Lite Stories And Reels Shelf Hider** | Hides top Stories and Reels shelves from the news feed for a distraction-free reading layout. |
| **Facebook Lite Strict Permission Stripper** | Strips Contacts, Calendar, Fine/Coarse Location, Phone State, and Call-Answer permissions from AndroidManifest.xml for minimal-footprint browsing. |
| **Facebook Lite Telemetry And Oxygen Shield** | Disables Analytics2, MemoryDump, GraphQLExposeWorker, FirstPartyMessagingAppsDetectionService, Oxygen updater services, LastUsedTimestampProvider, and strips AD_ID/GET_TASKS/READ_CALL_LOG permissions. |
| **Facebook Lite Update And Consent Silencer** | Disables PlayCore update prompts, age-consent wrappers, and background app-update download receivers. |
| **Facebook Lite Upsell And Backup Nudge Blocker** | Hides Encrypted Backups upsell prompts and cross-app Messenger/Facebook install banners. |
| **Facebook Lite Zero-Rated And Silent Guard** | Blocks background OpenZeroRatedCheckoutActivity and SilentAppActivity popups from interrupting your session. |

---

## Google Maps (com.google.android.apps.maps)

<img src="https://publicmetadata.co.uk/com.google.android.apps.maps" width="48" height="48" alt="">

**Supported versions:** `26.49.00.1032234246`

| Patch | Details |
|---|---|
| **120Hz Refresh Rate, Keep Awake &amp; Cockpit Night-Vision** | Unlocks 120Hz/144Hz panning smoothness, keeps display awake while driving, and adds scheduled night dimmer, cockpit red/amber tint, tunnel auto-dimmer, and OLED glare veil. |
| **AMOLED Black, Light Map &amp; Mono Power-Saving Filter** | True-black #000000 AMOLED with live Material 3 dynamic surface remapping (geo_sys/gm3/m3 tokens + OLED system bars), forced light map day mode, or monochrome 2D power-saving OLED dim filter. |
| **Ad, Ask Maps &amp; Sign-In Prompt Declutter + Debug Export** | Cleanly hides sponsored ad cards, Ask Maps promo chips, sign-in nags, and redundant account items, plus 1-tap runtime diagnostic snapshot export. |
| **Android Auto Two-Wheeler, C5 Display &amp; BYD DiLink EV Suite** | Declares Car App Library metadata, unlocks Two-Wheeler &amp; all travel modes on Android Auto, broadcasts live Turn-by-Turn to C5 displays, tracks Auto-Catcher stats, and embeds BYD EV range, GPS anti-flicker &amp; nav voice volume. |
| **Any Android Auto / Open Car Host &amp; EV Telemetry** | Unlocks Android Auto &amp; open-source Car Host manifest metadata for Clone &amp; non-GMS builds and reads BYD/AAOS EV battery telemetry. |
| **Average Speed Section Control, Weather &amp; Sun-Glare Compass** | Highway average-speed zone tracker with remaining safe-speed guidance, target-arrival countdown, zero-key Open-Meteo live weather pill, and offline solar azimuth sun-glare compass. |
| **Battery Thermal Shield, Nav Governor &amp; GPS Saver Pill** | Monitors battery temperature during navigation, warns and gently dims above threshold, paces thermal frames, and notifies on Battery-Saver GPS throttling. |
| **Biometric App Lock &amp; Recents Privacy Shield** | Protects Google Maps with fail-closed Biometric/PIN lock (AuroraBackGuard API 33–38) and blanks previews in Android Recents. |
| **Collapsed Search, Elevated Nav Controls &amp; Full POI Discovery** | Starts Maps with the bottom search sheet collapsed, elevates right-side navigation controls, hides Assistant triggers, keeps 3D buildings &amp; all POI icons visible, and adds Label chips &amp; review badges. |
| **Crisp Rectangular Card Corners &amp; Blue Pin Reticle** | Converts overly rounded material cards into crisp 3dp rectangular surfaces and adds an optional Blue Pin precision center reticle. |
| **Deep Outbound Telemetry &amp; Analytics Blocker** | Drops outbound Clearcut, Firebase logging, Crashlytics, and App Measurement requests cleanly at the HTTP connection layer. |
| **Double-Back to Exit Navigation Guard** | Requires pressing Back twice on MapsActivity so accidental back gestures never abort active navigation. |
| **Floating GPS Joystick, Ephemeral Privacy &amp; Rain Touch Lock** | Adds an on-screen N/S/E/W Virtual GPS Joystick, 1-tap Ephemeral Privacy auto-purge on exit, 2-second Rain &amp; Glove Touch Lock shield, Volume-Key zoom, and stationary OLED auto-dim. |
| **Fuel/EV Range Guardian, Trip Computer &amp; Split-Fare Studio** | 100% offline Haversine Trip Computer (VND/USD/EUR fuel &amp; EV costs), Fuel/EV Range Reserve Guardian (-15% buffer), Toll &amp; Split-Fare Receipt Calculator (1–20 riders), and 6-item pre-drive checklist. |
| **G-Force Telemetry, Impact Guard &amp; 1-Tap Emergency SOS** | Live accelerometer G-Force Friction Circle, lean-angle meter, 0–100 km/h sprint stopwatch, &gt;= 2.8g impact auto-SOS, and instant shareable Emergency SOS GPS card. |
| **GNSS Satellite Skyplot Radar, Anti-Spoof &amp; Tunnel Dead-Reckoning** | Multi-constellation GNSS polar skyplot radar (GPS/GLONASS/Galileo/BeiDou + Dual-Freq L5), anti-spoofing/jamming detector, and tunnel dead-reckoning distance estimator. |
| **Hardware GPS-Only / Network Location Switcher** | Lets you switch LocationManager between Auto, pure Hardware GPS-only (no Wi-Fi/Cell tracking), and Network-only modes. |
| **High-Contrast Turn Cards, Orientation &amp; Font/DPI Tuner** | Boosts turn-by-turn card contrast to WCAG AAA, locks orientation &amp; fullscreen immersive mode, and fine-tunes Maps font scale &amp; display DPI density. |
| **Live GPS Cockpit HUD, Speed Alert &amp; Fatigue Guard** | Floating real-time GPS speedometer &amp; heading HUD (km/h or mph) with EMA-smoothed altitude, road grade %, personal speed-limit warnings, and long-drive fatigue break reminders. |
| **Live Online Speed Cameras (OSM/Blitzer) &amp; ElevenLabs AI Voice** | Fetches nearby OpenStreetMap Overpass fixed speed/red-light cameras &amp; Blitzer feeds into the radar and bridges native TextToSpeech.speak to BYOK ElevenLabs neural navigation voices with MP3 caching. |
| **Local Saved Places Vault, Multi-Stop Optimizer &amp; Arrival Alarm** | 100% on-device Saved Places Vault (Home/Work/Favorites), Vietnamese diacritic search, 25-stop TSP 2-Opt route optimizer, and offline proximity arrival wake alarm. |
| **Manifest Permission Trimmer &amp; Android 9/10 Cert Backport** | Opt-in static Manifest trimmer removing non-essential Ad-ID/activity-recognition permissions, GPS Position Priority, standalone Play Protect Uncertified bypass, and Android 9/10 (minSdk 28) backport. |
| **Map Region Override &amp; Per-App HTTP/SOCKS5 Proxy Router** | Overrides ISO-2 map region/locale live and routes Maps network connections through a per-app Java HTTP/SOCKS5 proxy with automatic loopback bypass. |
| **Maps Aurora Control Hub &amp; Android 18 Guard** | [9 Features] • 100% Clean-Room Application Lifecycle Bootstrap (Zero Obfuscated Anchors) • Clean-Room Maps API Identity Bridge (X-Android-Package/X-Android-Cert &amp; Self-Cert Digest) &amp; Play Services Check Guard • Android 15–18 Beta Edge-to-Edge, PendingIntent &amp; Receiver Guard • Aurora X0R v5.1 Spatial Glass Hub (248 Locales / 17 RTL) • Draggable Floating X0R Hub Pill &amp; zaxor-maps://settings Deep Link • 1-Tap Smart Scenarios &amp; Undo • 1-Tap Safe Mode &amp; Crash Flight Recorder • Portable .kxprof &amp; SAF JSON Backup • Opt-In X0R Update Radar &amp; PII-Redacted Diagnostics<br><sub>Options: Default Hub language</sub> |
| **Maps Custom App Name &amp; Vector Adaptive Icon Studio** | [2 Features] • Split-Safe Custom Launcher Name (Default: Maps Aurora) • 6 Original KazeXor Geometric VectorDrawable Adaptive Icons (Obsidian Compass, Emerald Route, Neon Pin, Cyber Radar, Midnight OLED, Classic Light — Opt-in)<br><sub>Options: Custom launcher name, Original KazeXor vector launcher icon</sub> |
| **Maps GmsCore / MicroG-RE Compatibility Bridge** | [6 Features] • Complete Clean-Room MicroG-RE / Morphe GmsCore Router (Account Type com.google, 60+ Verified Auth/Location/Places/Phenotype/Clearcut Services &amp; Content URIs) • Injects SPOOFED_PACKAGE_NAME, Official Maps SHA-1 SPOOFED_PACKAGE_SIGNATURE &amp; Scoped &lt;queries&gt; • Relaxes GoogleSignatureVerifier, GooglePlayServicesUtilLight &amp; Phenotype FLAG_SYSTEM for Non-Root Sign-In • Supports Original MicroG Signature-Spoofing ROMs (Opt-in)<br><sub>Options: MicroG runtime variant</sub> |
| **Maps HTTPS Proxy &amp; User CA Certificate Trust** | [1 Feature] • Configures Android network_security_config to Trust User-Installed CA Certificates for Local Debugging or Enterprise Proxies Without Root (Opt-in) |
| **Maps Phenotype &amp; Hidden Features Lab** | Adds a live privacy-guarded Phenotype / GServices in-memory hook bridge, flag scanner, override studio, curated 3D/Immersive/Lane/EV hidden feature presets, and structural internal Activity launcher inside Maps X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Maps Play Store Auto-Update Version Lock** | [1 Feature] • Sets Manifest android:versionCode to Max Int (or Custom) to Block Unwanted Play Store / Aurora Store Overwrites (Opt-in)<br><sub>Options: Manifest versionCode</sub> |
| **Maps Side-by-Side Clone Package** | [3 Features] • 100% Clean-Room Coexistence Alongside Preinstalled System Google Maps (Essential on Pixel / Android 15–18) • Relocates Package, Authorities, Custom Permissions, Process Names, Activity-Aliases &amp; Android 13–18 DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION • Rewrites Matching Authority String Literals in DEX<br><sub>Options: Clone package name</sub> |
| **Multi-Touch Navigation Zoom Controls (+/-)** | Adds a clean-room floating +/- zoom cluster synthesizing smooth two-finger pinch gestures across all Google Maps versions. |
| **Mute Map Touch &amp; Navigation UI Haptics** | Optionally mutes map pinch, pin-drop, and navigation touch haptic feedback vibrations across Google Maps. |
| **Native Media Panel, Morphe YTM, Account Vault &amp; Send to Car** | Unlocks Morphe/ReVanced YouTube Music &amp; third-party media visibility with a closable Live Now-Playing card, deeply trims Google account sheet bloat, adds Account Switcher, Map Data Vault, and Send-to-Car. |
| **Navigation Audio Channel Router &amp; System TTS Pro** | Routes turn-by-turn guidance audio cleanly to car head-units (including BYD/Bluetooth HFP), warms up TTS, and supports System TTS engines (Sherpa-ONNX / Samsung). |
| **Offline GPX Recorder, Importer &amp; Waypoint Notes Vault** | Records GPS tracks to GPX 1.1 offline, imports external GPX waypoints, and stores private categorized waypoint &amp; route stop notes completely offline. |
| **Offline Map Cache Expiry Guard** | Better Offline Maps: lifts max selectable offline download area (12x larger region box, up to ~1.5M km²), recursively refreshes local offline tile/database caches, and extends OfflineManifest SQLite expiration timestamps (+10 years). |
| **Offline Parked-Car Saver, Meter &amp; Digital Compass Radar** | Saves your exact parked vehicle GPS pin 100% offline with parking-meter countdown alerts and a sensor-driven magnetic compass &amp; bearing/distance radar. |
| **Offline Speed Camera Radar, Waze Alerts &amp; Flock Detour** | Offline OSM speed-camera &amp; ALPR radar with ±45° heading-cone filter and speeding chime, Waze-format live community alerts, and Flock camera corridor detours. |
| **Picture-in-Picture (PiP) Guard &amp; Live-Update Suppressor** | Lets you toggle automatic Picture-in-Picture window entry live and optionally suppresses persistent Live Update navigation notifications. |
| **Third-Party Speed &amp; Camera Alert Receiver** | Registers a clean-room broadcast receiver so external speed-camera and navigation apps can display live alerts inside Maps. |
| **Timeline Region, Ultra-Clean Canvas &amp; Smart Auto-Recenter** | Non-root TelephonyManager SIM/network country spoof unlocking Timeline &amp; speed limits, full-bleed map canvas hiding bottom bar/chips/Live View AR, and timed Smart Auto-Recenter. |
| **Tracking-Free Clean Share, Link Expander &amp; External Maps** | Strips g_st, g_ep, utm_*, and fbclid tracking tags from shared Maps links, expands short maps.app.goo.gl URLs, and adds an external map link toolkit. |
| **True-Black OLED Driving Power-Saver Cockpit** | Adds a 1-tap minimal true-black #000000 OLED driving cockpit screen to slash display battery drain plus optional Android Auto template-only head-unit mode.<br><sub>Options: Android Auto template-only head-unit mode</sub> |
| **Universal Nav Vehicle Avatar, Hybrid Theme &amp; Freeform Status** | Unlocks Smooth Arrow, Coupe, Moto GP &amp; Ditto avatars across all travel modes with tunnel rhythm pulse, Hybrid Dark-Menu/Light-Map theme, Floating Freeform window, battery icon, and speed-limit sign. |
| **Universal OBD-II Telemetry, Odometer &amp; Pro Survey Toolkit** | Decodes ELM327 OBD-II PIDs (RPM/Coolant/Fuel), tracks GPS odometer maintenance &amp; Toll/Fuel expenses, converts WGS84 to VN-2000/UTM/DMS, measures polygon area, and encodes Convoy codes. |
| **Update Prompt Guard, Play Installer Spoof &amp; Telemetry Hygiene** | Spoofs Play Store installer source (API 29–38), suppresses forced update &amp; survey nags, and strips AD_ID &amp; advertising telemetry permissions (with optional strict offline profile).<br><sub>Options: Manifest permission hygiene profile</sub> |
| **VietMap Live &amp; WYN Non-Root Alert Widget Companion** | 100% non-root AppWidgetHost companion bridge reading VIETMAP LIVE / WYN speed-camera &amp; speed-limit alerts onto the Live GPS HUD with scoped &lt;queries&gt; visibility. |
| **Virtual GPS Mask &amp; Location Privacy Jitter Shield** | Live configurable virtual GPS coordinates and privacy jitter radius (50m–5km) via clean-room LocationManager.getLastKnownLocation bridge. |
| **Windshield HUD Mirror Projection &amp; Quick Cockpit Sheet** | Pure-#000000 OLED horizontally mirrored windshield HUD (EMA speed, speed-limit color shift, compass, road grade %, 4 night palettes) + long-press Quick Cockpit Sheet. |
| **Zero-Permission Now-Playing Floating Media Strip** | Shows a compact touch-friendly now-playing music strip inside Maps for Spotify, YT Music, Poweramp, Zing MP3, and TIDAL with zero extra permissions. |

---

## Google Photos (com.google.android.apps.photos)

<img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="48" height="48" alt="">

**Supported versions:** `8.3.0.1035852144`

| Patch | Details |
|---|---|
| **120Hz gallery refresh &amp; keep viewer awake** | Negotiates max 90/120/144Hz gallery refresh rate (with 30s thermal/battery guard) and keeps the screen awake in full-screen photo/video viewer. |
| **AMOLED pure black dark theme** | Dynamic semantic-luminance pure #000000 dark surfaces, bars, and gallery backdrops while leaving Light Mode untouched. |
| **Biometric &amp; PBKDF2 PIN app lock** | Protects Google Photos with fail-closed BiometricPrompt (BIOMETRIC_STRONG) and salted PBKDF2-100k PIN lock with exponential lockout and Predictive Back trap. |
| **Clean share, EXIF scrub, link sanitizer &amp; profiles** | Losslessly auto-scrubs GPS/EXIF/XMP/IPTC &amp; Motion trailers on JPEG Share, strips utm_*/fbclid/gclid/igsh tracking params from shared links, adds 1-tap Share Profiles (Original/Privacy/Compact/Copyright), and bridges Auto-Geo upload stamping. |
| **Custom app name &amp; launcher icons** | [Opt-In • 6 Icons] • Custom Launcher Display Label (default: Photos Aurora) • 6 Clean-Room Vector Adaptive Icons (Stock, Prism, AMOLED Black, Emerald, Cyber Indigo, Stealth) with Material You monochrome &amp; live switching<br><sub>Options: Custom application label, Initial launcher icon preset</sub> |
| **Customize bottom nav, floating dock &amp; Story fonts** | [5 Tabs + Dock + Fonts] • Selectively Hide Ask, Create, Updates, Collections, or Search Tabs • Native FloatingTabBarLayout pill styling &amp; StoryViewActivity custom typography live<br><sub>Options: Hide 'Ask' (AI) tab, Hide 'Create' tab, Hide 'Updates / Sharing' tab</sub> |
| **DCIM Camera roll &amp; per-folder backup control** | Keeps Screenshots and third-party DCIM subfolders out of mandatory Camera backup, unlocks individual cloud backup toggles for every subfolder inside DCIM, and fixes LocalMedia inCameraFolder classification. |
| **GmsCore / MicroG-RE support** | [2 Features] • Routes Google Play Services accounts, auth, Phenotype/MDD, push actions &amp; signature checks through MicroG-RE / Morphe GmsCore for non-root sign-in • Preserves active MicroG account across cold restarts &amp; guards Android 16–17 Dynamite certificate crashes<br><sub>Options: MicroG runtime variant</sub> |
| **Hide AI &amp; Gemini tools** | [6 Features] • Live Toggleable Hiding of Ask Photos • Gemini Integration • Help Me Edit • Magic Editor • Remix &amp; Photo-to-Video • Generative Create Tools |
| **Hide Google One, storage &amp; print store promos** | Hides Google One upgrade banners, backup nags, winback offers, account storage upsells, and photo-book/print store promotional cards while preserving real storage-full and legal notices. |
| **Hide Memories nags &amp; top stories carousel** | Suppresses 'Try this' launch cards, Creations promo tips, and optionally hides the top Memories stories carousel on the main photo grid. |
| **Immich &amp; WebDAV local NAS backup bridge** | Adds a zero-telemetry LAN/HTTPS backup mirror bridge allowing 1-tap redundant uploads of recent camera media to your self-hosted Immich server or local WebDAV/NAS without leaving Google Photos. [Off by default, toggle live in Aurora X0R] |
| **Install beside stock Photos (Clone)** | [Opt-In] • Renames package, all provider authorities (Samsung media-sync, Locked Folder, CleanShare), permissions, task affinities &amp; DEX literals for side-by-side install (requires GmsCore / MicroG-RE support)<br><sub>Options: Clone package name</sub> |
| **Lift 200 MiB media cap to 10 GiB (4K)** | Raises legacy 200 MiB client-side media size thresholds to 10 GiB so large 4K/60fps local videos back up smoothly. |
| **Live EXIF &amp; camera info viewer HUD** | Adds a compact viewer EXIF chip showing resolution, megapixels, camera lens, aperture, ISO, shutter speed, GPS risk, and 1-tap Clean Share. |
| **Local face clustering &amp; private album filters** | Enables on-device local face clustering, private &amp; shared album face filtering, union cluster filters, and auto-crop face detection directly on device. [Off by default, toggle live in Aurora X0R] |
| **Local, SD card &amp; USB OTG media scanner** | [2 Features] • Relaxes ContentResolverWrapper local read bottlenecks • Unlocks removable SD card &amp; USB OTG StorageVolume checks + zero-root 2-phase SAF scanner |
| **MX-style edge brightness &amp; volume viewer gestures** | Vertical drag along the outer-left edge adjusts brightness and outer-right edge adjusts volume in full-screen viewer without conflicting with zoom or swipe. |
| **Photos Aurora Settings Hub** | [28 Quick Studios] • Aurora v5.1 Spatial Glass Hub (222+ langs/17 RTL, Dual When ON/OFF cards, 1-Tap Smart Scenarios &amp; Undo, Safe Mode, Crash Flight Recorder, Update Radar, .kxprof Backup) • Universal Capture Location Engine (JPEG/MP4/PNG/WebP/GIF) &amp; Real-Time Auto-Geo Upload Interceptor • Hardware Target-MB Video Compressor (MediaCodec + Keep GPS) • Storage Hygiene (3-Zone SHA-256 Duplicates, dHash Blur/Similar, Corrupt Sweeper, Heavy Videos, System Trash) • Privacy Mosaic &amp; CCCD Watermark • RAW .dng Orphan Guard • Photos Wrapped • 4-Corner PDF Doc Scanner • 8x A/B Loupe • Target-KB Compressor &amp; Stitcher • Takeout JSON-&gt;EXIF &amp; GPS Home-Leak Auditor • .nomedia Shield &amp; Batch Renamer • Motion &amp; Ultra HDR Lab • Batch EXIF Date Fixer &amp; Film Frames • Local AES-256 .kxv Vault + Decoy PIN • HEIC-&gt;JPEG / Mute / .m4a / 4K Frame Grabber • Backup Dry-Run &amp; MicroG Health Monitor<br><sub>Options: Default settings language</sub> |
| **Photos Phenotype &amp; Dynamic Flag Lab** | Adds a live privacy-guarded Phenotype / GServices / Mendel in-memory hook bridge, flag scanner, override studio, curated Pixel experiment presets, and structural internal Activity launcher inside Photos X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Photos Play Store update shield** | [Opt-In] • Sets versionCode to Int.MAX_VALUE so Google Play never overwrites non-Clone patched Photos Aurora builds |
| **Photos zero-telemetry privacy shield** | [5 Features] • Deregister Clearcut/Primes/Surveys Phenotype • Disable Cronet &amp; Firebase Analytics • Remove AD_ID Permission • Null-Route HaTS Survey Hosts • Neutralize GrowthKit Startup |
| **Pro AI video boost, stabilization &amp; relighting** | Unlocks hidden Pro editor pipelines including Video Boost, Spotlight HDRNet/Kalman smoothing, Portrait Relighting high-res EPI, Sky native decrypt, Best Take face-count bypass, and cancellable video stabilization. [Off by default, toggle live in Aurora X0R] |
| **Proactive on-device AI &amp; MDD prefetcher** | Enables eager background pre-fetching of on-device AI editor models (Magic Eraser v3, Unblur, HDRify, Audio Eraser, Segmentation) while suppressing MDD schedule delays and low-tier model pruning. [Off by default, toggle live in Aurora X0R] |
| **RAW retention &amp; Locked Folder readiness** | Preserves local RAW/DNG copies after upload (blocks post-upload RAW deletion &amp; skip-RAW), enforces Locked Folder readiness flags, enables Memory slideshow controls, and stops shortened Trash retention on non-default gallery devices. [Off by default, toggle live in Aurora X0R] |
| **Recents thumbnail &amp; capture privacy shield** | Independently blanks Google Photos previews in Android Recents and guards windows with owned FLAG_SECURE protection. |
| **Restore Creations &amp; Made-for-You archive** | Re-enables classic Made-for-You Creations cards, saved creations buttons, and raw creation downloads, paired with an offline Creations Archive exporter inside Aurora Hub. [Off by default, toggle live in Aurora X0R] |
| **Safe Delete &amp; Cloud-Sync 2-tap warning guard** | Requires tapping Trash/Delete twice within 4s while warning clearly that main Delete removes both Cloud and local device copies. |
| **Smart 4K upload cap, grace window &amp; power guard** | Live Smart Video Backup Cap (Unlimited, &lt;50/200/500 MB, Photos-Only), Backup Grace Window (15m/1h/6h/24h hold for culling new shots), plus Charging-Only, Battery &amp; Anti-Roaming backup guard.<br><sub>Options: Default video backup size cap</sub> |
| **Spoof Pixel device profile** | [3 Features] • Generation-Isolated Pixel XL (4K Unlimited Original Quality) default across Build &amp; all 3 PackageManager APIs • Single-App Hybrid 4K + Pixel 10 AI split-identity routing • Strict Media3/ExoPlayer/CameraX/WorkManager exclusion for native 4K speed<br><sub>Options: Initial Pixel device profile</sub> |
| **Storage hygiene, cache &amp; screenshot auto-expiry** | Full-gallery 3-zone SHA-256 duplicate finder, dHash blur/similar &amp; corrupt sweeper, heavy video finder (&gt;= 100 MB), safe cache cleaner &amp; .nomedia shield, aging screenshot/receipt auto-expiry (7/14/30/90d), swipe cleaner, and Android 11+ reversible System Trash. |
| **TV Cast 2-tap guard &amp; double-back exit** | Hides or requires 2-tap confirmation on the TV Cast button and requires pressing Back twice within 2s on Home and viewer so accidental gestures never cast or exit Photos. |
| **Timeline folder filter &amp; filename EXIF date restorer** | [4 Features] • Live MediaStore Folder Auto-Discovery • Blocklist &amp; Allowlist SQLite Tokenizer Rewriter • Restores EXIF dates from Zalo/Messenger/FB/Pixel/Screenshot filenames |
| **Video speed, loop, autoplay &amp; grid preview guard** | Persistent video speed presets (0.5x–2.0x), outer-edge hold-to-2x boost, auto-loop, start muted, headphone-disconnect auto-pause, loudness normalizer, and stops muted grid video autoplay previews.<br><sub>Options: Default video playback speed, Auto-loop videos by default, Start videos muted</sub> |
| **Viewer brightness, OLED night dimmer &amp; Ultra HDR SDR** | Auto-boosts brightness in full-screen viewer, applies a 0–65% warm amber OLED night dimmer, locks viewer windows to anti-glare SDR (1.0x HDR headroom), plus orientation lock &amp; monochrome viewing. |

---

## Hypic (com.xt.retouchoversea)

<img src="https://publicmetadata.co.uk/com.xt.retouchoversea" width="48" height="48" alt="">

**Supported versions:** `10.4.0`

| Patch | Details |
|---|---|
| **Hypic 30-Minute Eye-Break &amp; OLED Border Saver** | Reminds you to rest your eyes during detailed retouching sessions. [Toggle in Settings: Live] |
| **Hypic AI Filter Cache Auto-Cleaner** | Safely trims stale temporary AI filter cache while preserving all user photos. [Toggle in Settings: Live] |
| **Hypic Album &amp; Gallery Banner Ad Blocker** | Hooks AlbumBannerAdSwitch and GalleryBannerAdSwitch getters to disable in-gallery banner ads. [Toggle in Settings: Live] |
| **Hypic Anti-Phishing &amp; Punycode Guard** | Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Hypic. [Toggle in Settings: Live] |
| **Hypic Aurora Control Hub** | Installs the exclusive Aurora v6.0 Control Hub inside Hypic Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating. |
| **Hypic Bedtime Warm Dimmer** | Applies an adjustable warm night screen overlay inside Hypic to reduce eye strain. [Toggle in Settings: Live] |
| **Hypic Biometric Vault App Lock** | Protects Hypic behind an API 29+ BiometricPrompt &amp; device PIN curtain with fail-closed FLAG_SECURE protection. [Toggle in Settings: Live] |
| **Hypic Color-Accurate sRGB Night Dimmer Bypass** | Temporarily pauses warm screen tint during color grading so tones stay accurate. [Toggle in Settings: Live] |
| **Hypic Custom Launcher Label** | Changes Hypic's launcher display name to a custom label. |
| **Hypic Discover &amp; Community Feed Tab Hider** | Keeps Hypic focused 100% on photo editing by hiding distracting community feeds. [Toggle in Settings: Live] |
| **Hypic Double-Back Exit Confirmation** | Requires pressing Back twice within 2 seconds to prevent accidental exits in Hypic. [Toggle in Settings: Live] |
| **Hypic Duplicate Export Copy Guard** | Prevents gallery clutter from accidental repeated saves of the same edit. [Toggle in Settings: Live] |
| **Hypic Editor Gesture Hint &amp; Tooltip Silencer** | Hides repetitive pinch-and-drag onboarding tooltips inside the photo editor. [Toggle in Settings: Live] |
| **Hypic Export EXIF &amp; GPS Privacy Scrubber** | Protects location privacy by scrubbing sensitive GPS and device tags from exported photos. [Toggle in Settings: Live] |
| **Hypic Export TikTok &amp; CapCut Cross-Promo Hider** | Removes post-export cross-promotion banners so saved photos finish cleanly. [Toggle in Settings: Live] |
| **Hypic Export Watermark Guard** | Hooks VEWatermarkParam entities getter/setter to keep exported photos clean. [Toggle in Settings: Live] |
| **Hypic Flip-to-Hide Panic Shield** | Placing your phone face-down instantly covers Hypic with an opaque black privacy veil. [Toggle in Settings: Live] |
| **Hypic High Refresh Rate Unlocker** | Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Hypic. [Toggle in Settings: Live] |
| **Hypic High-Quality Export Preset Guard** | Prioritizes maximum sharpness and minimal compression when saving portraits. [Toggle in Settings: Live] |
| **Hypic High-Res Multi-Layer Memory Hygiene** | Pairs cache hygiene with smooth high-refresh responsiveness on large photos. [Toggle in Settings: Live] |
| **Hypic Keep Screen Awake Guard** | Prevents the display from sleeping while actively using Hypic. [Toggle in Settings: Live] |
| **Hypic Launch Trending Templates Carousel Hider** | Trims trending template carousels on launch so you reach your gallery faster. [Toggle in Settings: Live] |
| **Hypic OLED Pure Black Canvas** | Applies a true #000000 pure black canvas and system bars in dark mode on Hypic. [Toggle in Settings: Live] |
| **Hypic Organized Export Gallery Hygiene** | Keeps edited exports tidy alongside cache pruning for a clean gallery. [Toggle in Settings: Live] |
| **Hypic Original Aspect-Ratio Export Guard** | Supports clean framing without accidental social auto-crop surprises. [Toggle in Settings: Live] |
| **Hypic Paid AI Avatar &amp; Yearbook Banner Hider** | Removes intrusive AI Avatar and Yearbook upsell cards from the launch hub. [Toggle in Settings: Live] |
| **Hypic Play Store Update Shield** | Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Hypic. |
| **Hypic Portrait 1:1 Sharpness Canvas Focus** | Keeps the photo canvas crisp at maximum display refresh rate during fine retouching. [Toggle in Settings: Live] |
| **Hypic Preserve Original Photo Timestamp** | Helps maintain chronological gallery ordering for edited photos. [Toggle in Settings: Live] |
| **Hypic Recents &amp; Screenshot Privacy Veil** | Applies FLAG_SECURE to blank Hypic previews in Android Recents and prevent unauthorized screen capture. [Toggle in Settings: Live] |
| **Hypic Rule-of-Thirds &amp; Golden-Ratio Guide** | Adds an opt-in composition overlay to align portraits with studio precision. [Toggle in Settings: Live] |
| **Hypic Side-by-Side Clone Package** | Renames package &amp; authorities to com.xt.retouchoversea.x0r ('Hypic X0R') so you can install alongside stock Hypic. |
| **Hypic Smooth 120Hz Before/After Comparator** | Keeps the editor canvas locked at peak display refresh rate for crisp comparisons. [Toggle in Settings: Live] |
| **Hypic Studio Night Volume Guard** | Keeps preview sound effects capped while editing photos at night. [Toggle in Settings: Live] |
| **Hypic Telemetry &amp; Analytics Shield** | Suppresses background advertising-ID and analytics telemetry signals in Hypic. [Toggle in Settings: Live] |
| **Hypic Tracking Link Sanitizer** | Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Hypic. [Toggle in Settings: Live] |
| **Hypic Unused Cloud Sticker Preload Saver** | Helps minimize unnecessary background asset bloat and keeps storage lean. [Toggle in Settings: Live] |
| **Hypic VIP &amp; Template Popup Declutter** | Hides intrusive VIP subscription and template promo banners in the editor. [Toggle in Settings: Live] |

---

## Instagram (com.instagram.android)

<img src="https://publicmetadata.co.uk/com.instagram.android" width="48" height="48" alt="">

**Supported versions:** `458.0.0.58.163`

| Patch | Details |
|---|---|
| **Instagram 120Hz Smooth Scroll Refresh Lock** | Locks Instagram activities to the highest supported display refresh mode (90Hz/120Hz/144Hz). |
| **Instagram AR Effects &amp; Asset Slimmer** | Blocks heavy Spark AR effect pre-fetching and background wake-up sync pings to keep storage, RAM, and battery lean. [Off by default, toggle live in Aurora Hub] |
| **Instagram Accidental Like, Follow &amp; Call Guard** | Adds configurable confirmation prompts before accidental Likes, Follows/Unfollows, and DM Audio/Video calls while scrolling. [Off by default, toggle live in Aurora X0R] |
| **Instagram Allow Screen Sleep When Paused** | Allows normal screen timeout whenever Reels or video playback is paused. [Off by default, toggle live in Aurora Hub] |
| **Instagram Anonymous Live &amp; Instants Shield** | Optionally suppresses outbound Live join presence pings and Instants seen receipts without disturbing live video streams. [Off by default, toggle live in Aurora Hub] |
| **Instagram Audio Clarity 5-Band EQ Studio** | Provides a live 5-band Equalizer and Voice Clarity Loudness Enhancer for Reels and Stories. |
| **Instagram Aurora Control Hub** | Installs the exclusive Aurora v6.0 Settings Hub entry inside Instagram Settings, dynamic launcher shortcut, and opt-in floating quick-access pill (default OFF) with Safe Mode, .kxprof backup, and strictly isApplied-gated controls. |
| **Instagram Auto Eco Mode, Cache Cleaner &amp; Pro Media HUD** | Throttles background media on cellular or low battery, clears bloated media caches, blocks Meta crash/tracker/popup endpoints, enables Shake-to-Open Hub, and shows a Codec/Bitrate/FPS HUD. [Off by default, toggle live in Aurora Hub] |
| **Instagram Auto-Expand Long Captions** | Expands truncated post and Reel captions automatically. [Off by default, toggle live in Aurora Hub] |
| **Instagram Auto-Scroll Home Feed** | Provides hands-free automatic scrolling across the Home Feed. [Off by default, toggle live in Aurora Hub] |
| **Instagram Auto-Scroll Photo Carousels** | Automatically advances multi-slide Carousel posts at a comfortable pace. [Off by default, toggle live in Aurora Hub] |
| **Instagram Auto-Scroll Reels Feed** | Automatically advances to the next Reel once the current clip ends. [Off by default, toggle live in Aurora Hub] |
| **Instagram Back Closes Comment Media** | Uses the system Back gesture to cleanly dismiss full-screen comment media. [Off by default, toggle live in Aurora Hub] |
| **Instagram Background Audio &amp; Clean Live PiP** | Keeps Reels and Live audio playing in the background, adds Clean Live overlay declutter, and supports Picture-in-Picture windowing. [Off by default, toggle live in Aurora Hub] |
| **Instagram Batch Carousel Media Saver** | Downloads every photo and video in a multi-slide Carousel post in one batch. [Off by default, toggle live in Aurora Hub] |
| **Instagram Bio, Comment Copy &amp; Inline Translator** | Unlocks clean 1-tap copying for profile Bios, captions, and comments plus quick inline translation support. [Off by default, toggle live in Aurora X0R] |
| **Instagram Biometric &amp; PBKDF2 PIN Lock** | Locks Instagram behind a local PBKDF2-HMAC-SHA256 PIN prompt when resuming from background. |
| **Instagram Block Blend Visit Reporting** | Prevents reporting visits to shared Blend feeds. [Off by default, toggle live in Aurora Hub] |
| **Instagram Block Crash &amp; Diagnostics Uploads** | Stops background crash dumps and mobile diagnostic telemetry uploads. [Off by default, toggle live in Aurora Hub] |
| **Instagram Block Feed View History Pings** | Blocks outbound Home Feed seen-state telemetry endpoints. [Off by default, toggle live in Aurora Hub] |
| **Instagram Block Incoming VoIP Calls** | Blocks incoming Instagram audio and video call signaling requests. [Off by default, toggle live in Aurora Hub] |
| **Instagram Block Reels Watch History Pings** | Blocks outbound Reels watch-history logging endpoints at the Tigon layer. [Off by default, toggle live in Aurora Hub] |
| **Instagram Block Vanish Mode Swipe-Up** | Prevents accidentally triggering disappearing messages when swiping up in DMs. [Off by default, toggle live in Aurora Hub] |
| **Instagram Boost DM Voice Playback Speed** | Adds 1.25x, 1.5x, and 2.0x playback speed controls for DM voice notes. [Off by default, toggle live in Aurora Hub] |
| **Instagram Carousel Navigation Arrows &amp; Quick Save** | Adds left/right Carousel arrows, skips the collections tray on Save, exposes Save in the 3-dot post menu, and pins Saved on profiles. [Off by default, toggle live in Aurora Hub] |
| **Instagram Center Contact Names in Chats** | Centers conversation titles cleanly inside Direct Message headers. [Off by default, toggle live in Aurora Hub] |
| **Instagram Chat Bubbles &amp; Composer Customizer** | Customizes DM chat bubbles, centered thread titles, compact Active Now strip, composer plus/action buttons, one-time badges, and chat link copying. [Off by default, toggle live in Aurora Hub] |
| **Instagram Chat-Only Minimalist Mode** | Transforms Instagram into a focused Direct Messages client by hiding Feed, Explore, and Reels surfaces on demand. [Off by default, toggle live in Aurora Hub] |
| **Instagram Circadian Eye Shield &amp; OLED Pixel-Shift** | Automatically ramps blue-light warmth from 20:00 to 00:00 while periodically micro-shifting fixed HUD chrome by +-1.5dp to prevent OLED burn-in. [Off by default, toggle live in Aurora Hub] |
| **Instagram Clean Share Tracking URLs** | Strips igsh, igshid, utm_*, and fbclid tracking query parameters from shared Instagram links. |
| **Instagram Clipboard Tracking Auto-Sanitizer** | Automatically strips igsh, igshid, utm_*, and fbclid tracking query parameters whenever an Instagram URL is copied to the clipboard. [Off by default, toggle live in Aurora X0R] |
| **Instagram Close-Friends Post Guard &amp; Smart Quiet Alerts** | Confirms before publishing public Stories, masks sensitive notification text, enforces notification grouping, and schedules local DM reminders. [Off by default, toggle live in Aurora Hub] |
| **Instagram Comment Search, Auto-Expand &amp; Quiet Keyboard** | Adds inline comment search, opens comments without auto-popping the keyboard, auto-expands and preserves post captions, and curbs endless comment scroll. [Off by default, toggle live in Aurora Hub] |
| **Instagram Compact Active Now Strip** | Compacts the Active Now avatar row in Direct Messages for cleaner vertical space. [Off by default, toggle live in Aurora Hub] |
| **Instagram Confirm Before Pull-to-Refresh** | Asks confirmation before refreshing the Home feed so you never lose your scroll place. [Off by default, toggle live in Aurora Hub] |
| **Instagram Control Mini Reel Above Comments** | Enables pause and seek controls on the minimized Reel above the comments drawer. [Off by default, toggle live in Aurora Hub] |
| **Instagram Copy Direct Links From Chat Buttons** | Adds quick clean-link copying directly from shared chat card buttons. [Off by default, toggle live in Aurora Hub] |
| **Instagram Copy Reels Closed Captions** | Copies live Closed Captions text from Reels to the clipboard in 1 tap. [Off by default, toggle live in Aurora Hub] |
| **Instagram Creator 9:16 Safe-Zone Guide** | Renders a touch-transparent 9:16 Reels and Story safe-zone canvas overlay so captions, text, and subjects never get covered by Instagram UI buttons. [Off by default, toggle live in Aurora Hub] |
| **Instagram Custom Branding, Like FX &amp; iOS Share Style** | Customizes Home header text, like-heart animations, iOS-style shared post cards, and Aurora visual styling preferences. [Off by default, toggle live in Aurora Hub] |
| **Instagram Custom Font Scale &amp; Typography Studio** | Allows independent in-app typography scaling (75%–140%) inside Instagram X0R. |
| **Instagram Custom Launcher Icon** | Replaces Instagram's launcher logo with any custom PNG/WebP icon path or switches to one of 13 built-in designer icons (Throwback, Neon, Flame, Floral, Kpop, Metal, Slime, etc.). [Packaging option: static + live switcher]<br><sub>Options: Custom PNG/WebP icon path (optional), Built-in Instagram Designer Icon Preset</sub> |
| **Instagram Custom Typeface &amp; Apple Emoji Pack** | Enables custom TTF font profiles, Story typography presets, and iOS-style emoji rendering preferences across Instagram text surfaces. [Off by default, toggle live in Aurora Hub] |
| **Instagram Custom Version Code Override** | Overrides android:versionCode inside AndroidManifest.xml so patched builds stay protected from unintended Play Store updates.<br><sub>Options: Custom Android Version Code</sub> |
| **Instagram DM Anti-Phishing &amp; Call Blocker Shield** | Guards against suspicious/shortened DM links, blocks unwanted Instagram VoIP calls, and prevents accidental swipe-up Vanish Mode activation. [Off by default, toggle live in Aurora Hub] |
| **Instagram DM Message Bookmark Vault** | Bookmarks important DM snippets locally for instant offline lookup. [Off by default, toggle live in Aurora Hub] |
| **Instagram DM Phishing Link Warning Guard** | Inspects DM URLs for shorteners, punycode, IP-literals, and lookalike phishing domains. [Off by default, toggle live in Aurora Hub] |
| **Instagram DM Quick-Reply Macros &amp; Message Bookmarks** | Provides offline /slash quick-reply macro expansion, unlimited local chat pinning, and 1-tap DM message bookmarking inside Aurora Hub. [Off by default, toggle live in Aurora Hub] |
| **Instagram DM Scroll Anchor &amp; Media Swipe Gallery** | Preserves DM scroll position across tab switches, adds local chat history search/export tools, and enables swipe-through galleries for shared chat media. [Off by default, toggle live in Aurora Hub] |
| **Instagram DM Voice Note Speed &amp; Media Saver** | Adds 1.25x-2.0x DM voice-note playback speed presets, voice message saving, and direct DM photo/video archival into scoped storage. [Off by default, toggle live in Aurora Hub] |
| **Instagram Disable Automatic Video Looping** | Stops Reels and feed videos from automatically repeating at the end. [Off by default, toggle live in Aurora Hub] |
| **Instagram Disable Double-Tap Like Gesture** | Blocks accidental double-tap likes on Feed posts via the Window touch proxy. [Off by default, toggle live in Aurora Hub] |
| **Instagram Disable Feed Video Autoplay** | Stops videos in Home Feed from playing automatically until tapped. [Off by default, toggle live in Aurora Hub] |
| **Instagram Disable Horizontal Tab Swiping** | Prevents unintended horizontal swipes between Home, Camera, and Direct. [Off by default, toggle live in Aurora Hub] |
| **Instagram Disable Swipe-to-Camera Gesture** | Blocks accidental left-edge swipes from launching the Story camera. [Off by default, toggle live in Aurora Hub] |
| **Instagram Display Profile Posts as List** | Offers a clean vertical list mode for browsing profile posts. [Off by default, toggle live in Aurora Hub] |
| **Instagram Doomscroll Timer &amp; Bedtime Curfew** | Tracks active on-device Instagram minutes and alerts when your session limit or bedtime curfew is reached. |
| **Instagram Double-Back Exit Guard** | Requires pressing Back twice within 1.8 seconds to avoid accidentally closing Instagram. |
| **Instagram Ear Health Safe Volume Ceiling** | Caps media volume to a configurable safe percentage whenever Instagram resumes. |
| **Instagram Ephemeral Screenshot Alert Shield** | Suppresses ephemeral media screenshot notification pings when active. [Toggle live in Aurora X0R] |
| **Instagram Exact Timestamps &amp; Hidden Likes Revealer** | Formats exact post, Reel, and Story publication timestamps and surfaces hidden like counts cleanly on media cards. [Off by default, toggle live in Aurora Hub] |
| **Instagram Explore &amp; Search History Purge** | Blocks recent-search tracking pings at the Tigon network layer and declutters search recommendation clutter. [Off by default, toggle live in Aurora X0R] |
| **Instagram Export Saved Posts to Markdown** | Exports saved post links and captions to clean offline JSON/Markdown backups. [Off by default, toggle live in Aurora Hub] |
| **Instagram External Browser &amp; Custom Share Domain** | Routes external links to your system browser instead of the in-app webview and rewrites shared URLs to custom preview domains such as vxinstagram. [Off by default, toggle live in Aurora Hub] |
| **Instagram External Media Downloader Handoff** | Forwards clean media URLs directly to external downloaders such as Seal or yt-dlp. [Off by default, toggle live in Aurora Hub] |
| **Instagram Extract Reels Audio to M4A** | Extracts standalone audio tracks from Reels into Music/InstagramX0R. [Off by default, toggle live in Aurora Hub] |
| **Instagram Feed Video Scrub Seekbar** | Displays a scrubbable progress seekbar beneath feed videos. [Off by default, toggle live in Aurora Hub] |
| **Instagram Filter Reels by Caption Keywords** | Hides Reels whose captions match your offline blocked-keyword list. [Off by default, toggle live in Aurora Hub] |
| **Instagram Filter Spam &amp; Bot Comments** | Hides automated bot, promo, and link-in-bio spam comments automatically. [Off by default, toggle live in Aurora Hub] |
| **Instagram Flip-to-Hide Panic Shield** | Instantly mutes media, blacks out the screen, and arms PIN lock within 0.2s whenever you flip your phone face-down using the hardware accelerometer. [Off by default, toggle live in Aurora Hub] |
| **Instagram Following-First &amp; Custom Startup Tab** | Launches Instagram directly into the chronological Following feed or Direct Messages inbox instead of the algorithmic Home feed. [Off by default, toggle live in Aurora Hub] |
| **Instagram Force Grouped Android Notifications** | Groups Instagram alerts cleanly into a single expandable Android notification channel. [Off by default, toggle live in Aurora Hub] |
| **Instagram Force SDR &amp; Anti-HDR Brightness Guard** | Enforces comfortable SDR color presentation and caps sudden HDR peak brightness boosts on Reels and feed photos. [Off by default, toggle live in Aurora Hub] |
| **Instagram Full Story Highlight Archiver** | Archives an entire profile Story Highlight collection into a dedicated folder. [Off by default, toggle live in Aurora Hub] |
| **Instagram Full-Screen Profile Avatar Viewer** | Opens high-resolution profile avatars in a full-screen viewer with 1-tap save. [Off by default, toggle live in Aurora Hub] |
| **Instagram Gesture Guards &amp; Double-Tap Like Blocker** | Disables accidental double-tap likes, swipe-to-camera, tab swiping, accidental comment-tap replies, and unconfirmed pull-to-refresh. [Off by default, toggle live in Aurora Hub] |
| **Instagram Ghost DM Read-Receipt Blocker** | Prevents Direct Message threads from sending seen/read watermarks when active. [Toggle live in Aurora X0R] |
| **Instagram Ghost Mode Accidental Action Lock** | Blocks accidental likes, story replies, and publishing actions while Ghost Mode is armed so stealth browsing never leaks activity. [Off by default, toggle live in Aurora Hub] |
| **Instagram Ghost Mode Like Blocker** | Blocks accidental likes while Ghost Mode is active. [Off by default, toggle live in Aurora Hub] |
| **Instagram Ghost Mode Post Blocker** | Blocks accidental publishing actions while Ghost Mode is active. [Off by default, toggle live in Aurora Hub] |
| **Instagram Ghost Mode Reply Blocker** | Blocks accidental story replies while Ghost Mode is active. [Off by default, toggle live in Aurora Hub] |
| **Instagram Ghost Story Viewer Shield** | Suppresses outbound Story seen-receipt pings while keeping Instagram Live broadcasts 100% untouched. [Toggle live in Aurora X0R] |
| **Instagram Granular Action Button &amp; Settings Row Hider** | Provides fine-grained switches to hide Like, Save, Reels Save, Share, Repost, sharesheet Group button, Audio icon, Reels 2x popup, comment GIFs/emoji row, Reels comment bar, Story reply box, DM search bar, and Settings rows. [Off by default, toggle live in Aurora Hub] |
| **Instagram Granular Feed, Story &amp; Profile Surface Hider** | Provides fine-grained switches to hide the Stories tray, Home feed posts, Explore grid, Highlights, Comments, Captions, Profile counts/tabs/banners, activity bubbles, and subtitle lines. [Off by default, toggle live in Aurora Hub] |
| **Instagram HD Media, Reels, Story &amp; Avatar Saver** | Adds a clean-room scoped-storage HD downloader for Instagram photos, Reels, Stories, and profile avatars directly into Pictures/InstagramX0R and Movies/InstagramX0R. [Off by default, toggle live in Aurora X0R] |
| **Instagram Hardware AV1 &amp; HEVC Reels Decode** | Exposes hardware AV1/HEVC video decoding presets to reduce heat and battery drain during long Reels sessions. [Off by default, toggle live in Aurora X0R] |
| **Instagram Hide AI-Labeled Reels** | Filters out Reels tagged with AI-generated content labels. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Already-Watched Reels** | Suppresses duplicate Reels you have already viewed in recent sessions. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide App Store Rating Prompt** | Prevents in-app Play Store rating prompts from interrupting browsing. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Audio Icon on Posts** | Hides the floating audio mute/unmute icon overlay on feed posts. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Comment GIFs &amp; Emoji Row** | Hides the quick-emoji bar and GIF attachments inside comment sections. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Community Standards Banner** | Hides repetitive Community Standards reminder banners above comments. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide DM Inbox Search Bar** | Hides the top search bar inside the Direct Messages inbox. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide DM Media Seen Receipts** | Prevents opened/viewed receipts on Direct Message photos and videos. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Explore Media Grid** | Hides the Explore discovery grid while keeping the Search bar functional. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Feed Like Buttons** | Hides the heart/like button beneath feed posts. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Feed Save Buttons** | Hides the bookmark/save button beneath feed posts. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Floating Activity Bubbles** | Hides floating friend-activity bubbles overlaid on Reels and posts. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Group Button on Sharesheet** | Hides the Create Group shortcut inside the Instagram sharesheet. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Hidden DM Requests** | Hides the Hidden Requests entry inside the Direct Messages inbox. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Home Feed Posts** | Hides algorithmic Home feed posts for distraction-free messaging and search. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Instagram Plus Upsells** | Removes Instagram Plus and Meta Verified subscription upsell cards. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Instants Read Receipts** | Prevents outbound seen receipts when viewing Instants media. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Instants Shelf** | Removes the Instants media shelf from your Instagram navigation and inbox. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Live Broadcasts in Reels** | Removes live broadcast cards injected into the Reels feed. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Live Viewer Presence** | Suppresses outbound Live join and viewer heartbeat pings without disturbing live video playback. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Low-View Reels** | Filters out low-view spam Reels below a configurable view threshold. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Made-With-Edits Badges** | Removes promotional Made-with-Edits badges from Reels overlays. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide New Message Suggestions** | Hides the floating New Message button and suggested DM contact cards. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Notes Tray in Inbox** | Hides the Notes bubble tray at the top of Direct Messages. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Notes on Profile Avatars** | Hides floating Note bubbles attached to profile pictures. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Paid Partnership Reels** | Hides sponsored paid-partnership Reels from your clips stream. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Post Captions Overlay** | Hides caption text overlays on Reels and feed posts for clean media viewing. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Post Comments Section** | Hides the comments preview and comment drawer entry on posts. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Post Repost Button** | Hides the Repost/Reshare action button on posts and Reels. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Post Share Button** | Hides the paper-plane share button on feed posts. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Profile Banners &amp; Tabs** | Hides promotional profile banners and unused secondary profile tabs. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Profile Follower Counts** | Hides Followers and Following numeric counters on profile headers. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Profile Highlights Tray** | Hides the Story Highlights tray on user profile screens. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Push Notification Prompts** | Hides recurring turn-on-notifications prompts inside the feed and inbox. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Reels 2x Speed Popup** | Hides the floating 2x speed indicator popup while fast-forwarding Reels. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Reels Comment Input Bar** | Hides the bottom comment composer bar and author comment pills on Reels. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Reels Save Button** | Hides the save button inside the Reels action rail. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Stories Tray on Home** | Hides the Stories tray across the top of the Home feed. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Story Reply Composer** | Hides the Send Message reply box at the bottom of the Story viewer. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Subtitle Line Under Names** | Hides location, paid-partnership, and secondary subtitle lines under usernames. [Off by default, toggle live in Aurora Hub] |
| **Instagram High-Res Media Upload Enabler** | Unlocks high-bitrate Reels, Story, and 20-item carousel MobileConfig presets inside Instagram X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Instagram Highest-Resolution Photo Loader** | Requests maximum available photo resolution across feed and profile grids. [Off by default, toggle live in Aurora Hub] |
| **Instagram Inbox-Only Lock &amp; Hidden Threads Vault** | Locks Direct Message inbox screens independently from the feed and hides private thread entries behind a local secret trigger. [Off by default, toggle live in Aurora Hub] |
| **Instagram Inline Comment Keyword Search** | Searches comments on any post or Reel by keyword offline. [Off by default, toggle live in Aurora Hub] |
| **Instagram Instants Gallery Saver &amp; Uploader** | Saves incoming Instants media directly to Pictures/InstagramX0R and enables uploading existing gallery photos and videos as Instants. [Off by default, toggle live in Aurora Hub] |
| **Instagram Jump Profile Grid to Date** | Jumps directly to posts around any chosen date on a profile grid. [Off by default, toggle live in Aurora Hub] |
| **Instagram Keep HDR on Photo Uploads** | Preserves HDR gain maps and wide color gamut when uploading photos. [Off by default, toggle live in Aurora Hub] |
| **Instagram Keep HDR on Video Uploads** | Preserves 10-bit HDR color metadata when uploading Reels and Stories. [Off by default, toggle live in Aurora Hub] |
| **Instagram Keep Screen Awake on Reels &amp; Stories** | Prevents screen timeout while watching Reels, Stories, or Live broadcasts. |
| **Instagram Keep Scroll Position in Home** | Preserves your exact scroll anchor in Home Feed across tab switches. [Off by default, toggle live in Aurora Hub] |
| **Instagram Keyboard GIFs &amp; Primary-General Inbox** | Enables system keyboard GIF insertion in DM composers and unlocks Primary/General inbox tab separation for personal accounts. [Off by default, toggle live in Aurora Hub] |
| **Instagram Launch Directly on DM Inbox** | Opens Instagram straight into Direct Messages on startup. [Off by default, toggle live in Aurora Hub] |
| **Instagram Launch Directly on Following Feed** | Opens Instagram straight onto the chronological Following feed instead of algorithmic Home. [Off by default, toggle live in Aurora Hub] |
| **Instagram Liquid Glass &amp; Material 3 Surface Theme** | Applies translucent Liquid Glass navigation and chat chrome, Material 3 accent palettes, rounded media corners, and anti-smear dark gray (#121212). [Off by default, toggle live in Aurora Hub] |
| **Instagram Local DM Reminders Scheduler** | Schedules local Android reminder notifications for follow-up DMs and posts. [Off by default, toggle live in Aurora Hub] |
| **Instagram Local Online Activity Ledger** | Records passive local online presence observations on-device without extra network calls. [Off by default, toggle live in Aurora Hub] |
| **Instagram Local Voice Call Recorder** | Adds an on-device scoped-storage call audio recorder bridge saving cleanly into Recordings/InstagramX0R with an explicit active indicator. [Off by default, toggle live in Aurora Hub] |
| **Instagram Long-Press Chat Previewer** | Previews Direct Message thread snippets locally without entering the room or firing outbound seen receipts. [Off by default, toggle live in Aurora Hub] |
| **Instagram Long-Press Media Zoom Viewer** | Enables long-press zoom inspection on feed photos and carousels. [Off by default, toggle live in Aurora Hub] |
| **Instagram Manual &amp; Post-Reply Read Receipts** | Holds Direct Message read receipts until you explicitly tap Mark Read or send a reply in that thread. [Off by default, toggle live in Aurora Hub] |
| **Instagram Manual DM Read Button Mode** | Requires an explicit manual action before sending DM read receipts. [Off by default, toggle live in Aurora Hub] |
| **Instagram Mark DM Read Only After Reply** | Holds DM read receipts until you send a reply in that conversation. [Off by default, toggle live in Aurora Hub] |
| **Instagram Mark View-Once Media Badges** | Highlights one-time photos and videos clearly inside Direct Message threads. [Off by default, toggle live in Aurora Hub] |
| **Instagram Mask Notification Preview Text** | Masks sender names and message snippets on lock-screen notifications. [Off by default, toggle live in Aurora Hub] |
| **Instagram Media Forensic &amp; Quote Inspector** | Passively observes loaded Instagram CDN media URLs so you can inspect CDN origin, copy clean tracking-free URLs, and save quotes offline in 1 tap. [Off by default, toggle live in Aurora Hub] |
| **Instagram Meta AI Surface &amp; Prompt Purge** | Hides Meta AI search prompts, floating AI buttons, and AI assistant clutter inside Instagram. [Toggle live in Aurora X0R] |
| **Instagram MicroG &amp; Signature Trust Bridge** | Improves GmsCore/MicroG compatibility, suppresses re-signed build integrity nags, and handles x86/ARM compatibility telemetry cleanly. [Off by default, toggle live in Aurora Hub] |
| **Instagram Mindful 5-Second Conscious Gate** | Adds a brief mindful breathing pause before entering distracting feeds. [Off by default, toggle live in Aurora Hub] |
| **Instagram MobileConfig &amp; Internal Developer Lab** | Adds a live privacy-guarded MobileConfig / Quick Experiments (QE) in-memory hook bridge, flag scanner, override studio, curated hidden feature presets, and structural Internal Developer Activity launcher inside Instagram X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Instagram Mute Heart &amp; UI Haptics** | Silences tactile vibration feedback on likes, double-taps, and UI interactions. |
| **Instagram Navigation Bar &amp; Notes Tray Customizer** | Hides the Notes tray, Instants shelf, hidden DM requests, and empty bottom gaps while customizing navigation tabs and Saved shortcuts. [Off by default, toggle live in Aurora Hub] |
| **Instagram Noisy Disconnect Auto-Pause Shield** | Automatically pauses Reels/Stories playback when headphones or Bluetooth audio disconnect. |
| **Instagram Notification Channel Customizer** | Customizes Instagram Android notification channel names, priority tiers, and smart notification grouping cleanly at runtime. [Off by default, toggle live in Aurora Hub] |
| **Instagram OLED Bedtime Comfort Veil** | Overlays a subtle warm extra-dim filter for comfortable late-night Instagram browsing. |
| **Instagram Offline 3x3 Profile Grid Planner** | Previews up to 9 local photos on an offline 3-column profile grid before publishing. [Off by default, toggle live in Aurora Hub] |
| **Instagram Offline Caption &amp; Hashtag Vault** | Adds an offline KazeXor vault inside the X0R Hub to store and copy reusable captions and hashtag sets. |
| **Instagram Offline DM Contact Notes &amp; Tags** | Attach private color-coded tags and personal notes to any @username completely offline on-device with instant search inside Aurora Hub. [Off by default, toggle live in Aurora Hub] |
| **Instagram Open Comment GIFs Fullscreen** | Expands comment GIF attachments into a full-screen viewer. [Off by default, toggle live in Aurora Hub] |
| **Instagram Open Comments Without Keyboard** | Prevents the soft keyboard from popping up automatically when opening comments. [Off by default, toggle live in Aurora Hub] |
| **Instagram Open Reel Links Directly on Reel** | Opens shared Reel links directly on that exact Reel without feed redirection. [Off by default, toggle live in Aurora Hub] |
| **Instagram Passive Friendship &amp; Unfollower Snapshot** | Displays mutual-follow indicators and records passive on-device follower diffs with zero API scraping or checkpoint risk. [Off by default, toggle live in Aurora Hub] |
| **Instagram Per-App HTTP &amp; SOCKS5 Proxy Router** | Routes Instagram JVM network traffic through a user-configured HTTP or SOCKS5 proxy. |
| **Instagram Per-Session Reels Quota Limiter** | Enforces a configurable maximum Reels count per browsing session. [Off by default, toggle live in Aurora Hub] |
| **Instagram Pinch-to-Zoom &amp; Full-Res Photo Viewer** | Unlocks full-resolution image display, pinch/long-press zoom on feed, comments, and Reels, plus full-screen profile avatar inspection. [Off by default, toggle live in Aurora Hub] |
| **Instagram Play Store update shield** | Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Instagram. |
| **Instagram Preserve Copied Post Captions** | Preserves full multi-line formatting and line breaks when copying captions. [Off by default, toggle live in Aurora Hub] |
| **Instagram Preserve EXIF GPS on Downloads** | Retains original EXIF metadata when archiving downloaded photos locally. [Off by default, toggle live in Aurora Hub] |
| **Instagram Press-and-Hold 2x Feed Speed** | Plays feed videos at 2x speed while holding the screen edge. [Off by default, toggle live in Aurora Hub] |
| **Instagram Prevent Reply on Comment Tap** | Stops tapping a comment body from accidentally triggering Reply mode. [Off by default, toggle live in Aurora Hub] |
| **Instagram Profile Reels Sorter &amp; Date Jumper** | Sorts profile Reels by views, likes, or date, jumps profile feeds to any calendar date, and adds a clean vertical list view for profile posts. [Off by default, toggle live in Aurora Hub] |
| **Instagram Profile Three-Dot &amp; Swipe Navigation Suite** | Expands 3-dot post/profile menus, enables swipe-left-to-open-profile, hides blocked users' posts immediately, and configures Back-leaves-Home behavior. [Off by default, toggle live in Aurora Hub] |
| **Instagram Quick Archive Active Story** | Adds a 1-tap shortcut to archive the currently viewed Story. [Off by default, toggle live in Aurora Hub] |
| **Instagram Recalled DM Vault &amp; View-Once Archive** | Preserves recalled/unsent Direct Messages and View-Once media metadata locally on-device (capped at 500 entries) with 1-tap inspection inside Instagram X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Instagram Recents Thumbnail Privacy Shield** | Applies FLAG_SECURE to mask Instagram thumbnails in the Android Recents overview. |
| **Instagram Reels Ambient Glow &amp; Blur Borders** | Applies subtle dynamic ambient glow around Reels and soft blurred letterbox borders for comfortable edge-to-edge playback. [Off by default, toggle live in Aurora Hub] |
| **Instagram Reels Audio Track &amp; Caption Extractor** | Extracts standalone audio tracks from Reels into Music/InstagramX0R and copies or exports live Closed Captions with 1 tap. [Off by default, toggle live in Aurora Hub] |
| **Instagram Reels Auto-Mute &amp; Volume Guard** | Automatically starts Instagram sessions with media volume muted when toggled on in Aurora X0R so Reels never blast audio unexpectedly. [Off by default, toggle live in Aurora X0R] |
| **Instagram Reels Double-Tap Seek &amp; Feed 2x Hold** | Adds left/right double-tap skip on Reels, press-and-hold 2x playback on feed videos, and feed/story scrub seekbar controls. [Off by default, toggle live in Aurora Hub] |
| **Instagram Reels Mini-Player, Resume &amp; Smart Sleep** | Controls the mini Reel above comments, opens Reel links on that exact Reel, resumes long videos/Reels/Home position, swipes saved Reels, and lets the screen sleep when paused. [Off by default, toggle live in Aurora Hub] |
| **Instagram Reels Scroll Lock &amp; Session Quota Guard** | Enforces Single-Reel scroll lock or a strict per-session Reels viewing quota backed by a 5-second Conscious Gate pause. [Off by default, toggle live in Aurora Hub] |
| **Instagram Reels Seekbar, Speed (0.5x–2.5x) &amp; Story Freeze** | Adds custom Reels playback speed presets (0.5x–2.5x), scrub seekbar control, and Disable Story Auto-Advance so Stories never skip automatically while reading. [Off by default, toggle live in Aurora X0R] |
| **Instagram Reels Tab &amp; Distraction Declutter** | Optionally hides the Reels navigation entry for a focused, distraction-free Instagram layout. [Toggle live in Aurora X0R] |
| **Instagram Reels Touch Lock &amp; Volume-Key Controls** | Adds accidental touch guard and hardware volume-key control support during Reels playback. |
| **Instagram Remember Preferred Reel Speed** | Keeps your chosen Reels playback speed sticky across clips. [Off by default, toggle live in Aurora Hub] |
| **Instagram Resume Long Video Position** | Remembers and resumes playback position on long videos. [Off by default, toggle live in Aurora Hub] |
| **Instagram Resume Reels After Scrolling** | Resumes interrupted Reels smoothly when returning to the clip. [Off by default, toggle live in Aurora Hub] |
| **Instagram Reveal Hidden Like Counts** | Surfaces hidden like counts on posts where authors hid the counter. [Off by default, toggle live in Aurora Hub] |
| **Instagram Reveal Hidden Story Mentions** | Surfaces hidden tagged accounts mentioned inside Stories. [Off by default, toggle live in Aurora Hub] |
| **Instagram Save Comment Photos &amp; GIFs** | Downloads photos and GIFs attached to post and Reel comments. [Off by default, toggle live in Aurora Hub] |
| **Instagram Save DM Photos &amp; Videos** | Saves standard photos and videos shared in Direct Message conversations. [Off by default, toggle live in Aurora Hub] |
| **Instagram Save DM Voice Notes** | Saves Direct Message voice messages locally into scoped audio storage. [Off by default, toggle live in Aurora Hub] |
| **Instagram Save Instants to Device Gallery** | Exports incoming Instants photos and clips directly to Pictures/InstagramX0R. [Off by default, toggle live in Aurora Hub] |
| **Instagram Screenshot &amp; Flag-Secure Unlocker** | Clears WindowManager FLAG_SECURE restrictions on foreground Instagram screens when enabled so screenshots remain unrestricted. [Off by default, toggle live in Aurora Hub] |
| **Instagram Search Map, Full Recents &amp; Activity Select-All** | Restores the Map shortcut on Search, disables Explore personalization, shows all recent searches, adds Select-All in Activity, searches blocked accounts, and lists sent follow requests. [Off by default, toggle live in Aurora Hub] |
| **Instagram Show Contact Last Active Time** | Displays locally recorded last-active timestamps for DM contacts. [Off by default, toggle live in Aurora Hub] |
| **Instagram Show Exact Post Timestamps** | Displays exact YYYY-MM-DD HH:mm publication timestamps on feed posts. [Off by default, toggle live in Aurora Hub] |
| **Instagram Show Exact Reel Timestamps** | Displays exact publication timestamps on Reels. [Off by default, toggle live in Aurora Hub] |
| **Instagram Show Exact Story Timestamps** | Displays exact posting timestamps inside the Story viewer. [Off by default, toggle live in Aurora Hub] |
| **Instagram Show Mutual Follow Indicator** | Displays a clean badge on profiles showing whether the user follows you back. [Off by default, toggle live in Aurora Hub] |
| **Instagram Show Watch Again in Feed** | Displays a clean Watch Again button at the end of feed videos. [Off by default, toggle live in Aurora Hub] |
| **Instagram Side-by-Side Clone Package** | Renames package &amp; authorities to com.instagram.android.x0r ('Instagram X0R') so you can install alongside stock Instagram. |
| **Instagram Single-Reel Vertical Scroll Lock** | Locks vertical Reels scrolling after opening a shared Reel link to eliminate doomscrolling. [Off by default, toggle live in Aurora Hub] |
| **Instagram Skip Ad Data Consent Reminder** | Suppresses ad-data personalization reminder dialogs. [Off by default, toggle live in Aurora Hub] |
| **Instagram Skip Contacts &amp; Location Prompts** | Automatically suppresses recurring contacts and location permission nags. [Off by default, toggle live in Aurora Hub] |
| **Instagram Skip Save Collections Picker** | Saves posts immediately in 1 tap without popping up the collections tray. [Off by default, toggle live in Aurora Hub] |
| **Instagram Smart Keyword &amp; Bot Comment Filter** | Filters Feed posts, Reels (including AI-labeled, paid partnership, and low-view clips), and spam/bot comments against user-defined offline keywords. [Off by default, toggle live in Aurora Hub] |
| **Instagram Smart Media Naming &amp; Batch Carousel Saver** | Saves photos, Reels, Carousels, Highlights, and comment images with clean @username_YYYYMMDD naming into per-author subfolders with external downloader handoff. [Off by default, toggle live in Aurora Hub] |
| **Instagram Smart Quiet Notification Hours** | Silences non-urgent Instagram notifications during user-selected quiet hours. [Off by default, toggle live in Aurora Hub] |
| **Instagram Split Notes Tray Into Rows** | Separates the Notes row cleanly from the Active Now inbox bar. [Off by default, toggle live in Aurora Hub] |
| **Instagram Sponsored Feed &amp; Reels Stripper** | Filters sponsored ad injection requests and promo surfaces across Home Feed and Reels. [Toggle live in Aurora X0R] |
| **Instagram Start Feed Videos With Sound** | Starts feed videos with audio enabled by default. [Off by default, toggle live in Aurora Hub] |
| **Instagram Start Media With Sound &amp; Auto-Scroll** | Starts feed videos, Reels, and Stories with sound enabled, disables forced video looping, and adds optional auto-scroll for Reels and Carousels. [Off by default, toggle live in Aurora Hub] |
| **Instagram Start Reels With Sound** | Starts Reels playback with sound enabled by default. [Off by default, toggle live in Aurora Hub] |
| **Instagram Start Stories With Sound** | Starts Stories playback with sound enabled by default. [Off by default, toggle live in Aurora Hub] |
| **Instagram Stealth Active Status &amp; Online Ledger** | Suppresses outbound active-now presence heartbeats while recording passive local last-seen observations on-device. [Off by default, toggle live in Aurora Hub] |
| **Instagram Stealth DM Typing Blocker** | Suppresses outbound Direct Message typing activity indicators when active. [Toggle live in Aurora X0R] |
| **Instagram Story Like Activity History** | Records local history of accounts that liked your Stories. [Off by default, toggle live in Aurora Hub] |
| **Instagram Story Loop, Mentions &amp; Viewer Ledger** | Loops active Stories, surfaces hidden story mentions, tracks local viewer and like history, and disables swipe-up quick reactions. [Off by default, toggle live in Aurora Hub] |
| **Instagram Story Playback Scrub Seekbar** | Adds interactive timeline scrubbing to video Stories. [Off by default, toggle live in Aurora Hub] |
| **Instagram Story Playback Speed Control** | Adds playback speed presets directly inside the Story viewer. [Off by default, toggle live in Aurora Hub] |
| **Instagram Story Priority Queue &amp; Zoom-Safe Playback** | Pins VIP/close-friend accounts to the start of the Stories tray, filters muted stories, and keeps stories playing smoothly while pinch-zooming. [Off by default, toggle live in Aurora Hub] |
| **Instagram Story Progress Bar, Ring Size &amp; Layout Studio** | Thickens the story progress bar, customizes story ring size &amp; timestamp format, smooths story opening, places story buttons below media, and shows story rings on saved posts. [Off by default, toggle live in Aurora Hub] |
| **Instagram Story Viewer Change Alerts** | Tracks new Story viewers locally and surfaces viewer list diffs. [Off by default, toggle live in Aurora Hub] |
| **Instagram Strip Unused Manifest Permissions** | Removes unnecessary ad-ID, ad-services, and sensor permissions from AndroidManifest.xml at patch time for tighter privacy. |
| **Instagram Suggested Posts &amp; Follow-Button Hider** | Hides 'Suggested for you' feed cards and distracting inline Follow/Subscribe buttons. [Toggle live in Aurora X0R] |
| **Instagram Suppress Background Wake-Up Syncs** | Reduces idle battery drain by suppressing background sync wake-ups. [Off by default, toggle live in Aurora Hub] |
| **Instagram Suppress Build Expired Nag** | Suppresses build-expiration warning popups on older or patched builds. [Off by default, toggle live in Aurora Hub] |
| **Instagram Suppress Snooze Warning Banner** | Removes snooze and nag warning banners across Instagram. [Off by default, toggle live in Aurora Hub] |
| **Instagram Swipe Left to Open Profile** | Enables swiping left on a post to jump straight to the author's profile. [Off by default, toggle live in Aurora Hub] |
| **Instagram Swipe Through Saved Reels Feed** | Enables continuous vertical swiping through saved Reels collections. [Off by default, toggle live in Aurora Hub] |
| **Instagram Tablet Phone-Layout &amp; Persistent Bars** | Forces phone layout on tablets/foldables, enables full-screen Home &amp; Reels, keeps Home/Reels top bars and tab bars visible on reel links &amp; profiles. [Off by default, toggle live in Aurora Hub] |
| **Instagram Tap Feed Video to Pause** | Makes tapping a feed video pause playback instead of toggling mute. [Off by default, toggle live in Aurora Hub] |
| **Instagram Threads Cross-Promo Suppressor** | Hides Threads (Barcelona) cross-promotion badges, cards, and upsells across the feed. [Toggle live in Aurora X0R] |
| **Instagram True Black OLED Surface** | Forces pure #000000 OLED window, status bar, and navigation bar chrome across Instagram. |
| **Instagram Unlimited Local DM Chat Pinning** | Maintains an unlimited local pinned-threads list inside Aurora Hub. [Off by default, toggle live in Aurora Hub] |
| **Instagram Upload EXIF Stripper &amp; HDR Preservation** | Strips GPS and device EXIF metadata before uploads while supporting HDR preservation and an offline 3x3 profile grid preview studio. [Off by default, toggle live in Aurora Hub] |
| **Instagram Upload Instants From Gallery** | Allows selecting existing gallery photos and videos when posting Instants. [Off by default, toggle live in Aurora Hub] |
| **Instagram VP9 Codec &amp; Playback Quality Lock** | Requests VP9 over AV1 on compatible devices, locks default streaming resolution, and enforces configurable mobile Data Saver caps. [Off by default, toggle live in Aurora Hub] |
| **Instagram View Sent Follow Requests** | Adds quick access to inspect pending follow requests you have sent. [Off by default, toggle live in Aurora Hub] |
| **Instagram Virtual GPS Location Spoofer** | Provides an offline coordinate preset &amp; custom latitude/longitude spoofer studio for Instagram location tagging without root or mock-location flags. [Off by default, toggle live in Aurora Hub] |
| **Instagram Watch &amp; Feed History Blocker** | Blocks outbound Reels watch-history, Feed view-history, and Blend visit telemetry pings at the Tigon request layer. [Off by default, toggle live in Aurora Hub] |
| **Instagram Zero Advertising ID &amp; Telemetry Guard** | Neutralizes Google Advertising ID lookups inside Instagram for enhanced privacy hygiene. |
| **Instagram Zoom Comment Photos Fullscreen** | Enables pinch-to-zoom inspection on photos posted inside comments. [Off by default, toggle live in Aurora Hub] |
| **Instagram custom app name** | Changes Instagram's launcher display name to a custom label. |

---

## Locket Widget (com.locket.Locket)

<img src="https://publicmetadata.co.uk/com.locket.Locket" width="48" height="48" alt="">

**Supported versions:** `2.4.1` `2.2.3`

| Patch | Details |
|---|---|
| **120Hz Refresh Lock, Start Tab &amp; Mute Haptics** | Locks smooth 120Hz display refresh rate, sets your preferred initial startup tab, and optionally silences haptic vibrations.<br><sub>Options: Display refresh rate mode, Default start tab</sub> |
| **24/7 Camera Overlays &amp; Endless Caption Studio** | Unlocks all camera overlays 24/7 with granular category filters, unlimited multi-line caption lengths, and quick caption templates.<br><sub>Options: Max caption lines, Max multiline caption length, Max single-line caption length</sub> |
| **35mm Half-Frame Diptych &amp; 4-Shot Photobooth** | Composes Olympus Pen F 35mm half-frame side-by-side diptychs and live 4-shot burst photobooth film strips. |
| **3D QR Friend Code, Groups Chat &amp; @Handles** | Unlocks 3D QR friend scanner, Groups chat &amp; Rollcall, displays @handles in friend lists, and adds cached @username lookup fallback. |
| **9:16 Story Card &amp; Aesthetic Text Status Studio** | Generates share-ready 9:16 Instagram/TikTok Story Cards and minimalist gradient/clock Text-Only status moments. |
| **Ad-Free History &amp; Zero-Telemetry Blocker** | Removes Nimbus history/feed ads and blocks AppsFlyer, Amplitude, Sentry, and Firebase analytics telemetry. |
| **Adaptive Wi-Fi Video Autoplay Control** | Configures Wi-Fi-only or tap-to-play video autoplay and start-muted playback to save mobile data and battery. |
| **App icon studio (35 icons)** | [35 Icons] • Visual 35-Icon Launcher Picker (Gold, 3D Pastel, Neon, Waves, Flowers, Gems &amp; Year of the Horse) live inside Settings + prevents auto icon reset |
| **Auto-Save Sent, VIP Friends &amp; Batch Exporter** | Auto-saves your sent moments and incoming VIP friends' moments, plus batch gallery exporter, HD avatar viewer/saver, offline chat transcripts, and account link export. |
| **BeReal-Style Dual-Camera PiP Studio** | Captures simultaneous front-and-rear picture-in-picture moments with customizable corner placement, border style, scale, and lens swap. |
| **Biometric App Lock &amp; Panic Privacy Blur** | Protects Locket &amp; chats with fail-closed biometric/PIN lock plus instant shake-to-lock panic screen blur. |
| **Catch Up Recap Deck &amp; 24/7 Monthly Rewind** | Unlocks the Catch Up friend recap deck and keeps Monthly Rewind accessible 24/7 all month long. |
| **CineStill 800T Halation &amp; Light Leak FX** | Applies analog CineStill 800T red halation bloom, vintage light leaks, grain, and chromatic RGB film effects. |
| **Composition Grid, Horizon &amp; Outdoor HUD** | Overlays Rule-of-Thirds / Golden Ratio grids, haptic virtual horizon level, sensor telemetry, and high-contrast outdoor HUD. |
| **Custom .cube 3D LUT Cinema Grading** | Imports and renders standard .cube 3D LUT cinema color grading files with adjustable intensity in real time. |
| **EXIF &amp; GPS Photo Privacy Scrubber** | Automatically strips GPS coordinates and camera model EXIF metadata from outgoing moments before upload. |
| **Exact Timestamps, Caption Copy &amp; Keep Awake** | Replaces vague relative times with exact clock/date timestamps, enables long-press caption copy, and keeps the screen awake while browsing. |
| **Forced-Update Skip &amp; Email Sign-In** | Skips forced version-wall prompts on patched builds and always shows the direct Email sign-in button on login. |
| **Freehand Doodle &amp; Privacy Mosaic Editor** | Draws freehand ink annotations and pixelates sensitive faces, plates, or text with adjustable privacy mosaic blocks before sending. |
| **Friend Mute, Retract Sent &amp; Secret Moment Vault** | Locally hides selected friends from feed, mutes per-friend alerts, unlocks retract/unsend on sent items, and adds offline moment search &amp; biometric vault. |
| **GPU Video Filters &amp; Retro Stamp Sync** | Syncs your active GPU film filter, retro quartz date stamp, and no-crop aspect fit seamlessly onto recorded videos. |
| **Gallery Still-Photo Upload &amp; Flash Swap** | Uploads existing still photos straight from your gallery with optional Flash-to-Gallery button swap and auto-shutter handoff. |
| **Ghost Friends Radar &amp; Locket Wrapped Studio** | Tracks inactive friend activity offline, builds Locket Wrapped stats &amp; charts, and exports Polaroid 3x3 / 9:16 / 35mm Bestie Collage posters. |
| **Global Custom .ttf/.otf Font Studio** | Applies 8 curated fonts or imported .ttf/.otf files, bold weight, and 85%–125% UI text scaling live across Locket Compose 2.2.3+ UI, widgets, and captions.<br><sub>Options: Default global app font, Crisp bold weight, UI text size scale (%)</sub> |
| **Gold Accent Palette, AMOLED &amp; Backdrop Blur** | Live Native 2.2.3+ Jetpack Compose &amp; RN theming: 12 WCAG Gold/accent swatches + custom #HEX, true-black AMOLED + 10 curated dark backdrops, 5 card/chat surface styles, Android 12+ backdrop blur, and local self star badge.<br><sub>Options: Dark backdrop theme (or #RRGGBB), Card &amp; chat surface style, Gold &amp; brand accent color (or #RRGGBB)</sub> |
| **Hardware H.264 Boomerang &amp; Photo Reels** | Encodes smooth hardware H.264 boomerang loops and multi-photo kinetic slideshow reels ready to send directly to Locket. |
| **Hide Upsells, Rollcall &amp; Streak Nudge Banners** | Declutters your feed by hiding Gold referral banners, Rollcall prompts, friend recommendation cards, and daily streak nudges. |
| **High-Clarity Media &amp; 92% JPEG Upload** | Upgrades photo resolution, 92% JPEG clarity, 1080p video capture bitrate/duration, and forces clean JPEG encoding.<br><sub>Options: Photo upload size (px), Photo JPEG quality (%), Video recording resolution, +1 more</sub> |
| **History Emoji Reactions &amp; Custom Quick-React** | Restores history emoji reactions, preserves smooth reaction particle animations on Native 2.2.3+ &amp; RN, and lets you customize your pinned quick-react emoji bar.<br><sub>Options: Custom quick-react emojis</sub> |
| **Hold-to-Torch LED &amp; Viewfinder Mic Mute** | Enables continuous hold-to-torch LED lighting on the camera icon plus a 1-tap microphone mute toggle during video capture. |
| **Home Widget Scheduler, Minimal &amp; VIP Slideshow** | Configures 1–720m widget sync interval with battery throttle, clean frameless minimal widget mode, and VIP home slideshow frames.<br><sub>Options: Widget sync interval (min), VIP Widget frame style</sub> |
| **Instant Shutter &amp; Snapshot Fallback** | Cuts camera shutter latency, adds fast preview snapshot fallback on slow HAL devices, and prevents accidental double-shutter captures. |
| **Integrity Attestation &amp; TLS Pinning Guard** | Provides App Check placeholder fallback on modified builds and optional OkHttp CertificatePinner bypass. |
| **Interactive 0.5x–5x Zoom Bar &amp; Tap Stops** | Keeps the optical zoom pill always visible with hardware-clamped 0.5x–5x tap stops and a smooth interactive zoom picker.<br><sub>Options: Zoom tap stops</sub> |
| **Interactive Sticker &amp; PNG Cutout Editor** | Places, drags, pinches, and rotates custom stickers and transparent PNG cutouts right on top of your Locket canvas. |
| **Landscape Viewfinder &amp; Home Gallery Preview** | Unlocks smooth landscape camera orientation rotation and shows your latest camera-roll thumbnail directly on the home viewfinder. |
| **Live Remote Config Flag Explorer** | Inspects and experiments with live Firebase Remote Config feature flags directly inside Locket Aurora Settings. |
| **Live Viewfinder Pro Color Tone Lab** | Adjusts color temperature, contrast, saturation, film fade, and live LUT preview directly on the Locket camera pipeline. |
| **Local Offline Camera Drafts Vault** | Saves unfinished photo/caption drafts locally with optional auto-archiving so you can polish and send them later. |
| **Locket Core &amp; Aurora Hub** | Firebase Release Signature Compatibility + Aurora v5.1 Spatial Glass Hub (222+ languages, Dual When ON/OFF cards, 1-Tap Scenarios &amp; Undo, Safe Mode, Live Hook Health, Crash Flight Recorder &amp; Portable .kxprof Backup). |
| **Locket Gold Suite &amp; Anytime Message Retract** | Unlocks Locket Gold entitlement locally and enables Undo Send for chat messages past the 24-hour window. |
| **Locket Play Store update shield** | [Opt-In] • Sets manifest versionCode to Int.MAX_VALUE so Google Play never overwrites patched Locket while returning real versionCode in-app |
| **Locket custom app name** | [Opt-In] • Changes Locket's home-screen launcher label (e.g. Locket Aurora / Locket Gold) without changing package ID<br><sub>Options: Launcher app name</sub> |
| **Memories Calendar, Streak Guard &amp; Send Queue** | Browse saved moments on a visual Memories calendar with favorites, daily streak guard reminders, and a scheduled Locket send queue. |
| **Moment Recall Vault, Unsent Chat &amp; Screenshot** | Preserves cached deleted Moments and unsent chat messages locally, and clears FLAG_SECURE for screenshots. |
| **Native UI Polish &amp; Upload Size HUD** | Adds live JPEG/MP4 upload payload size HUD diagnostics and native UX polish toggles (QR tooltips, username suggestions, festive icon). |
| **No-Crop Gallery Blur Fit &amp; Polaroid Frame** | Fits vertical and wide gallery photos cleanly inside square Locket frames with blurred backdrop padding or classic Polaroid borders. |
| **Optical 0.5x Fisheye, Bokeh &amp; Auto-HDR FX** | Simulates 0.5x fisheye wide-angle distortion, creamy optical lens bokeh, and balanced local Auto-HDR tone mapping. |
| **Poll, Streak, Live Badges &amp; Music/Weather Spoofer** | Adds interactive Poll/Streak/Zodiac caption cards, live battery/love-days/music photo badges, custom Now-Playing Music &amp; 12-Zodiac spoofers, reliable Weather/Location spoofing, and offline caption/music history. |
| **Pro Exposure EV, Focus Ring &amp; Night Boost** | Adds live viewfinder EV exposure slider, tap focus ring HUD, low-light night boost, smooth autofocus, and optical distortion correction. |
| **Real-Time GPU Film Filters &amp; Recipe Book** | 15 real-time GPU iOS/film viewfinder filters, Fujifilm-style Film Recipe Book (8 curated looks + .kxfilm share codes), Pro-Mist glow, Leica frames, and Laplacian Best-Shot sharpness ranker.<br><sub>Options: Default live camera filter, Filter blend intensity (%)</sub> |
| **Rear Camera Default &amp; Unmirrored Selfie** | Optionally launches directly onto the rear lens and unmirrors front-camera selfies so text reads naturally. |
| **Recents Thumbnail &amp; Lockscreen Push Shield** | Blanks Locket previews in Android Recents and redacts sender/caption content on lockscreen push notifications. |
| **Retro Film Date Stamp &amp; EXIF Signature** | Stamps authentic quartz film dates and real EXIF lens/focal-length/ISO camera signatures onto captured moments.<br><sub>Options: Date stamp style, Date stamp corner, Date stamp LED color</sub> |
| **Selfie Screen Flash &amp; Viewfinder Brightness** | Adds a warm/cool soft-box front screen flash for low-light selfies and automatic viewfinder brightness boost. |
| **Silent Shutter &amp; Mechanical Shutter Sounds** | Silences forced OEM shutter sounds or plays crisp mechanical film-camera shutter audio profiles (Leica / Nikon / Polaroid). |
| **Smooth Camera UI &amp; Photo Resolution Cap** | Boosts viewfinder UI frame smoothness and lets you cap high-megapixel camera captures for fast, crisp uploads. |
| **Stealth Moment &amp; Chat Ghost Mode** | Views friends' Locket moments and direct chats discreetly with manual mark-as-seen control. |
| **Video Slow-Mo, 2x Speed, BGM &amp; Voice FX** | Controls video export speed (slow-motion / 2x), mute audio export, fun Voice FX presets, and custom MP3/M4A background music mixing. |
| **Vietnamese Viral &amp; Seasonal Caption Packs** | Adds curated caption presets, keeps holiday/seasonal overlays unlocked year-round, and includes the Vietnamese viral caption pack. |
| **Volume-Key Zoom, Self-Timer &amp; Remote Shutter** | Binds hardware volume buttons to optical zoom or capture, adds a 1–60s self-timer, Bluetooth headset remote shutter, and shake gestures.<br><sub>Options: Volume rocker action, Default self-timer (s)</sub> |
| **Watermark-Free Moment &amp; Clean Share Downloads** | Downloads any photo or MP4 video moment directly in full quality without Locket share watermarks. |
| **Widget Privacy Blur, Quick Tiles &amp; Encrypted Backup** | Adds tap-to-shuffle &amp; privacy blur on home widgets, Quick Settings tiles, launcher shortcuts, and encrypted .zaxor backup. |
| **Zero-Recrop Square Video Passthrough** | Preserves crisp square video quality without destructive double-recropping or aggressive re-compression. |
| **iOS-Smooth History &amp; 120Hz FlashList Gallery** | Unlocks fluid iOS-style history scrolling, 120Hz FlashList grid rendering, and expanded 60-month history cache &amp; friend limits. |

---

## Messenger (com.facebook.orca)

<img src="https://publicmetadata.co.uk/com.facebook.orca" width="48" height="48" alt="">

**Supported versions:** `590.0.0.61.199`

| Patch | Details |
|---|---|
| **Accidental call confirmation prompt** | Shows a localized confirmation dialog before starting an audio or video call so accidental taps never ring anyone. [Toggle in Settings: Live] |
| **Anti-expiry version code guard** | Raises android:versionCode in AndroidManifest.xml (default 2147483647) to stop Play Store auto-updates while preserving Messenger's real versionCode for its own internal self-reads (AppComponentManager/JobScheduler/ACRA).<br><sub>Options: Spoofed versionCode, Spoofed versionName (optional)</sub> |
| **Anti-scam &amp; spam message detector** | Detects common offline scam, fake courier, and phishing patterns in incoming messages and flags them with a high-visibility warning. [Toggle in Settings: Live] |
| **Auto media cache hygiene** | Reclaims gigabytes of stale temporary Messenger media cache older than 7 days while preserving login sessions and preferences. [Toggle in Settings: Live] |
| **Auto-archive played voice notes** | Automatically saves each voice message you play to Recordings/Messenger via non-root MediaStore (SHA-256 deduplicated). [Toggle in Settings: Live] |
| **Auto-collapse bottom bar on scroll** | Enables Messenger's native scroll-away behavior so the bottom navigation bar smoothly hides as you scroll down your chat list (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Auto-mute inline chat videos** | Automatically mutes MediaPlayer volume on inline chat videos so accidental taps never blast audio in public or offices. [Toggle in Settings: Live] |
| **Avatar HD zoom &amp; saver** | Lets you view and download full-resolution profile avatars through the Liquid Glass quality downloader with real file-size probing. [Toggle in Settings: Live] |
| **Batch chat select &amp; restricted alerts** | Enables bulk chat selection workflows and restores local alerts for conversations in your Restricted list. [Toggle in Settings: Live] |
| **Biometric &amp; PIN app lock** | Adds an opt-in non-root BiometricPrompt &amp; device-PIN lock with a fail-closed FLAG_SECURE shield that automatically re-locks after backgrounding (immune to Master Pause). [Toggle in Settings: Live] |
| **Block Meta AI thread initiation** | Stops direct conversations with Meta AI and AI bots from opening via search, links, or the chat list. [Toggle in Settings: Live] |
| **Block Meta Audience Network SDK** | Disables Meta Audience Network ad SDK activities in Messenger's manifest so third-party ad activities cannot launch. |
| **Block Meta client analytics telemetry** | Stops Analytics2 upload services/receivers (releasing starter wakelocks cleanly), in-process upload starters, and native XAnalytics flush timers. [Toggle in Settings: Live] |
| **Blur behind menus (Android 12+)** | Adds native GPU backdrop blur behind long-press message/chat menus, popup sheets, and dialogs on Android 12+. [Toggle in Settings: Live] |
| **Bottom navigation tab layout studio** | Unlocks granular live switches in Messenger Aurora Hub to hide Notifications/People tabs or reveal Instants, Menu, People, and Settings bottom tabs. [Toggle in Settings: Restart] |
| **Business &amp; AI chat clutter surgeon** | Strips 3D Avatar stickers, business quick-reply/typing suggestions, inline event prompts, and mini-games in calls via individual Hub switches. [Toggle in Settings: Restart] |
| **Bypass forced passkey login nag** | Skips passkey prompts during sign-in so re-signed builds avoid attestation loops and fall back to password or device approval. [Toggle in Settings: Live] |
| **Cellular media preload saver** | Detects metered 4G/5G cellular connections and pauses background high-resolution media preloading to conserve mobile data. [Toggle in Settings: Live] |
| **Chat &amp; Profile menu declutter suite** | Lets you hide header audio/video call buttons, thread info rows, Customize theme upsells, Mark as read in long-press menus, and noisy Profile drawer rows. [Toggle in Settings: Live/Restart] |
| **Chat QR &amp; VietQR instant bridge** | Detects VietQR banking payloads and surfaces a quick QR image bridge inside Messenger Aurora without leaving the app. [Toggle in Settings: Live] |
| **Chrome Custom Tabs link bridge** | Opens shared web links in Android Custom Tabs (Chrome / Brave) so you keep browser cookies and ad-blocking while returning straight to chat on Back. [Toggle in Settings: Live] |
| **Classic emoji drawer &amp; caption studio** | Restores the classic emoji drawer layout, pins emoji search to the Emoji tab, and supports placing photo captions above media. [Toggle in Settings: Live/Restart] |
| **Clean copy (Strip invisible trackers &amp; formatting)** | Automatically strips invisible zero-width tracking characters (ZWSP/BOM) and tracking URL parameters when copying text from Messenger. [Toggle in Settings: Live] |
| **Clean inbox subtabs &amp; anti-spinner guard** | Hides cluttered All/Unread/Groups/Channels inbox subtabs and automatically removes Messenger's stuck 'Loading more chats' pagination spinner. [Toggle in Settings: Live] |
| **Clean tracking URLs** | Unwraps l.facebook.com / l.messenger.com link shims and strips fbclid, utm_*, igsh, si, and referral tracking parameters before opening clicked links. [Toggle in Settings: Live] |
| **Clear unread tab badge counters** | Hides red unread dots and badge counters on bottom navigation tabs and the top Facebook button. [Toggle in Settings: Restart] |
| **Clipboard image paste bridge** | Adds a one-tap bridge to paste copied images directly from the Android clipboard into your Messenger chat. [Toggle in Settings: Live] |
| **Clone package authority &amp; IPC shim** | Fixes encrypted backup prefs, TAM attachment authority checks, and push dedup provider URIs so renamed/cloned Messenger copies run cleanly. [Always active when applied] |
| **Coexist beside official Meta suite** | Namespaces shared Meta signature permissions in AndroidManifest and DEX so patched Messenger installs cleanly beside Facebook and other Meta apps without breaking component security. |
| **Compact inbox row density** | Reduces excess vertical row padding in the chat list so more conversations fit comfortably on screen at once. [Toggle in Settings: Live] |
| **Composer &amp; blocked-list privacy tidy** | Collapses secondary composer tools into the + drawer, hides the top new-message pencil button, and masks contact avatars on the Blocked Users list. [Toggle in Settings: Live] |
| **Confirm before quick reaction (Like 👍)** | Shows a confirmation dialog before sending accidental Hot Like / thumbs-up quick reactions in chats. [Toggle in Settings: Live] |
| **Contacts &amp; Secure Storage toolkit** | Enables sending Instants from device Gallery, surfaces direct Remove Contact actions, and unlocks E2EE Secure Storage reset controls. [Toggle in Settings: Live/Restart] |
| **Cross-app floating reference pin** | Pins clipboard text (bank accounts, addresses, order IDs) into a draggable Liquid Glass mini-card floating over other apps with 1-tap copy. [Toggle in Settings: Live] |
| **Custom Gallery picker package** | Targets a specific external Gallery or Photos app package (e.g. Google Photos or Samsung Gallery) when launching the media picker. [Packaging option]<br><sub>Options: Target Gallery package name</sub> |
| **Custom Messenger app name (Standard or Clone)** | Renames Messenger's home-screen launcher label independently (e.g., Notes, Work Chat, Messenger X0R) even without cloning the package. [Packaging option: static]<br><sub>Options: Custom launcher name</sub> |
| **Custom Messenger launcher icon** | Replaces Messenger's launcher icon with a custom PNG icon path on your device for personalization or home-screen disguise. [Packaging option: static]<br><sub>Options: Custom PNG icon path (optional)</sub> |
| **Custom chat audio studio** | Plays your custom notification chime or open-chat sound whenever a new message arrives in the active conversation. [Toggle in Settings: Live] |
| **Custom double-tap gesture** | Prevents accidental double-tap heart reactions while scrolling chat history or switches double-tap priority to copy/translate. [Toggle in Settings: Live] |
| **Custom home header** | Replaces the Messenger wordmark at the top of the chat list with your own custom title and optional centering. [Toggle in Settings: Live] |
| **Custom location pin share** | Creates clean shareable map pin links for any chosen meetup coordinates without exposing your real home GPS. [Toggle in Settings: Live] |
| **Declutter Friend Request prompts** | Hides inline Friend Request cards inside the main chat list. [Toggle in Settings: Restart] |
| **Declutter People You May Know cards** | Hides People You May Know suggestion sections at the top and bottom of your inbox. [Toggle in Settings: Restart] |
| **Declutter Search suggestion rows** | Removes null-state Suggested sections and People You May Know rows inside Messenger Search. [Toggle in Settings: Live] |
| **Decoy PIN panic vault mode** | Lets you configure a secondary decoy PIN on App Lock that opens Messenger in a clean facade while hiding sensitive threads and the Recalled Vault. [Toggle in Settings: Live] |
| **Deep telemetry &amp; Wi-Fi scan firewall** | Blocks Messenger from reading nearby Wi-Fi scan results and returns a zeroed, limit-ad-tracking advertising ID. [Toggle in Settings: Live] |
| **Deep telemetry &amp; dwell-time shield** | Drops attention/dwell-time analytics, inbox ad-click telemetry, MQTT live-connection logs, and installed-app/device-ID scans via individual Hub switches. [Toggle in Settings: Live] |
| **Direct Gallery-to-Composer bridge** | Injects photos and videos chosen from your external Gallery app straight into the active conversation composer without extra forwarding steps. [Toggle in Settings: Live] |
| **Direct Story media saver** | Adds Messenger's native Save option to the More options menu AND a floating ↓ HD multi-quality Story downloader with live file-size estimation (Original / High / Compact SD / Cover) on photo and video stories. [Toggle in Settings: Live] |
| **Direct external Gallery picker bridge** | Routes external Gallery/Photos picker intents directly through Fragment.startActivityForResult so tapping Photos/Gallery always launches cleanly on re-signed builds. |
| **Disable auto-playing GIFs &amp; animated stickers** | Stops GIFs and animated sticker loops from playing automatically in chats to save battery and reduce distraction. [Toggle in Settings: Live] |
| **Disable disappearing messages swipe-up** | Prevents accidental upward overscroll gestures inside a chat from toggling disappearing messages mode. [Toggle in Settings: Live] |
| **Disable rich URL link previews** | Prevents generating or fetching rich link preview cards in chats to save mobile data and prevent preview-fetcher IP/metadata leaks. [Toggle in Settings: Live] |
| **Disguised direct-chat home shortcut** | Pins a neutral home-screen launcher shortcut (e.g. Quick Notes) that jumps directly into Messenger with custom disguise labeling. [Toggle in Settings: Live] |
| **E2EE pinned message banner** | Displays a compact floating pinned-message bar at the top of end-to-end encrypted conversations with one-tap view, copy, and unpin. [Toggle in Settings: Live] |
| **Enable chat heads &amp; split screen** | Unlocks Chat Heads and Android 11+ Native Bubbles (with Bubble keyboard inset fix) and enables full Android multi-window split-screen support in AndroidManifest. [Toggle in Settings: Restart] |
| **Encrypted Vault backup (AES-256)** | Exports your Recalled Message Vault into a password-protected PBKDF2 + AES-256-GCM .x0r backup file under Download/Zaxor/Messenger/Backups/. [Toggle in Settings: Live] |
| **Ephemeral capture &amp; stealth screenshot shield** | Unlocks screen capture, unlimited View-Once replay, and automatic X0R Vault archiving on View Once / ephemeral media while suppressing Android 14+ and legacy screenshot detection alerts. [Toggle in Settings: Live] |
| **Exact message timestamps (HH:mm:ss &amp; timezone)** | Displays exact sent hour:minute:second (HH:mm:ss) and configurable contact timezone under chat messages, plus exact recall time (HH:mm:ss) on recalled messages and Vault entries. [Toggle in Settings: Live] |
| **Expanded full-height peek preview** | Expands the long-press chat preview sheet to 65% of screen height with drag-to-scroll support. [Toggle in Settings: Live] |
| **Extended character limit for Notes** | Raises the 60-character limit in Messenger Notes up to 500 characters (configurable live in Messenger Aurora: 60 / 120 / 250 / 500). [Toggle in Settings: Live]<br><sub>Options: Default Note character limit</sub> |
| **Fix videos that won't send (xHE-AAC)** | Transparently re-encodes xHE-AAC audio tracks to AAC-LC using Android MediaCodec so shared and picked videos always send cleanly. [Toggle in Settings: Live] |
| **Fluid horizontal chat slide transitions** | Applies smooth iOS-style horizontal slide animations when opening and closing conversations without breaking chat heads or bubbles. [Toggle in Settings: Live] |
| **Free voice playback speed (0.75x-3.0x)** | Unlocks custom voice note playback speeds from 0.75x up to 3.0x via Android MediaPlayer PlaybackParams with a Liquid Glass speed picker. [Toggle in Settings: Live] |
| **Full-sensor landscape rotation** | Unlocks full-sensor landscape rotation on Messenger activities via manifest orientation unlock and safe ActivityLifecycleCallbacks. [Toggle in Settings: Live] |
| **Ghost read-receipt shield** | Prevents Messenger from sending 'Seen' read receipts in both standard and E2EE MSYS chats while preserving manual Mark as read and local unread clearing. [Toggle in Settings: Live] |
| **Group sticker flood collapser** | Collapses consecutive bursts of spam stickers in busy group chats so important messages never get buried. [Toggle in Settings: Live] |
| **Hands-free drive TTS reader** | Reads incoming messages aloud through Bluetooth headsets using Android Text-to-Speech while driving or riding. [Toggle in Settings: Live] |
| **Hide AI unread summaries** | Hides Meta AI 'Summarize N unread messages' floating pills, unread divider summary links, and inbox summary pills. [Toggle in Settings: Live] |
| **Hide Active Now green-dot carousel** | Hides the horizontal Active Now online friends bar while optionally keeping Stories intact. [Toggle in Settings: Live] |
| **Hide Broadcast Channel &amp; Community suggestions** | Removes unsolicited Broadcast Channel and Community recommendation cards from inbox and search. [Toggle in Settings: Live] |
| **Hide Create story tile** | Removes the Create story tile at the start of the stories and notes row (588/589 dynamic parameter discovery). [Toggle in Settings: Live] |
| **Hide Facebook buttons &amp; shortcuts** | Hides cross-app Facebook toolbar buttons, Marketplace/FB drawer shortcuts, profile links, and share-to-Facebook buttons. [Toggle in Settings: Restart] |
| **Hide Instants + button** | Hides the floating Instants/Quicksnap + button on the right edge of your chat list and under chat heads. [Toggle in Settings: Live] |
| **Hide Marketplace inbox banners** | Hides Marketplace commerce folder banners and promotional cards cluttering the main inbox. [Toggle in Settings: Live] |
| **Hide chosen chats from list** | Lets you hide selected conversations from the main inbox list and unhide them anytime inside the Messenger Aurora Vault. [Toggle in Settings: Live] |
| **Hide growth &amp; notes upsell prompts** | Hides growth promotion cards and repetitive Notes NUX upsell bottom sheets. [Toggle in Settings: Restart] |
| **Hide stories and notes tray** | Hides the horizontal Stories and Notes tray at the top of the Chats inbox. [Toggle in Settings: Restart] |
| **Hide strangers in Search** | Removes non-contact strangers and More People suggestions from Messenger Search results. [Toggle in Settings: Live] |
| **Icon-only bottom navigation bar** | Removes text labels beneath bottom navigation icons while keeping accessibility descriptions intact. [Toggle in Settings: Restart] |
| **In-app patch update checker** | Adds an on-demand KazeXor GitHub Releases update checker directly inside Messenger X0R Settings Hub (Zero PII). [Toggle in Settings: Live] |
| **Inbox &amp; Moments declutter suite** | Removes Chat Moments cards, joined community folders, recent Reels in Search, recent photo tray cards, Your Story share targets, and Quicksnap surfaces. [Toggle in Settings: Live/Restart] |
| **Incognito Story viewer mode** | Prevents Messenger from reporting Story views back to Meta servers. [Toggle in Settings: Live] |
| **Incognito keyboard (No keyboard learning)** | Sets Android's IME_FLAG_NO_PERSONALIZED_LEARNING on Messenger's chat composer so Gboard and Samsung Keyboard never learn or cache your private chat words. [Toggle in Settings: Live] |
| **Independent Messenger font scale** | Customizes text size (85%-130%) exclusively inside Messenger without changing your phone's global font scale. [Toggle in Settings: Live] |
| **Inline floating video player** | Plays shared YouTube, TikTok, Instagram Reel, and Facebook Watch links in a floating window over your chat after phishing safety checks pass. [Toggle in Settings: Live] |
| **Inline message translator** | Surfaces a quick Translate (X0R) action when long-pressing text messages with VI/EN/JA/KO/ZH target selection, local caching, and optional pinned [Translated] badges below bubbles. [Toggle in Settings: Live] |
| **Invisible online presence mode** | Hides your online presence across MSYS, DGW PresenceWriteRequest, and MQTT /set_client_settings while keeping other people's green active dots visible. [Toggle in Settings: Live] |
| **Keep screen awake while reading chats** | Applies FLAG_KEEP_SCREEN_ON while reading long conversations or documents inside Messenger and releases it automatically on exit. [Toggle in Settings: Live] |
| **Keep taps in chat preview** | Prevents accidental taps on the long-press chat preview from opening the chat and sending Seen so you can safely scroll and interact inside the preview. [Toggle in Settings: Live] |
| **Keyword message shield** | Masks live chat messages matching your custom diacritic-insensitive keyword list to block spoilers or unwanted spam. [Toggle in Settings: Live] |
| **Late-night send confirmation guard** | Guards outgoing messages during configurable late-night hours (default 23:00-06:00) behind an extra confirmation step. [Toggle in Settings: Live] |
| **Launch chat URLs in external browser** | Opens clicked web links in your default external browser instead of Messenger's built-in in-app browser. [Toggle in Settings: Live] |
| **Liquid Glass accent color studio** | Customizes X0R Liquid Glass borders, glow badges, and controls live using 8 luxury palettes or any custom #RRGGBB hex code. [Toggle in Settings: Live] |
| **Liquid Glass chat quick-dock** | Adds an optional (default OFF) compact floating ✦ X0R Liquid Glass pill for 1-tap access to Notes, Reminders, Quick Macros, Any File Picker, Cache Cleaner, and AES-256 Vault Backup. [Toggle in Settings: Live] |
| **Liquid Glass smart inbox filter** | Adds a clean quick-filter bar for viewing Unread, Group, VIP, or Pinned conversations without Meta's cluttered inbox subtabs. [Toggle in Settings: Live] |
| **Live Messenger diagnostics cockpit (Zero PII)** | Adds a Liquid Glass diagnostics dashboard displaying live applied patch count, heap memory, Vault stats, and 1-tap redacted report copy. [Toggle in Settings: Live] |
| **Live call subtitles &amp; Android Auto bridge** | Provides an on-device live subtitle overlay for calls plus Android Auto and MicroG/GmsCore compatibility flags. [Toggle in Settings: Live] |
| **Live outgoing composer translator** | Translates your typed message directly inside the chat composer before sending so you can converse seamlessly across languages. [Toggle in Settings: Live] |
| **Local call duration ledger** | Maintains a private on-device call log recording Messenger caller names, exact HH:mm:ss timestamps, missed status, and duration. [Toggle in Settings: Live] |
| **Local consent-based call audio recorder** | Records both sides of voice and video calls via WebRTC Java audio threads into WAV files saved under Recordings/Messenger Calls with a floating Record/Stop pill. [Toggle in Settings: Restart] |
| **Long-press peek thread preview** | Enables Messenger's long-press chat preview so you can peek at messages without marking them read (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Lossless original-quality photo uploader** | Sends photos at maximum Ultra-HD quality (lossless JPEG passthrough + 98% anti-drop encoding for PNG/WebP/HEIC/4K, disabling UIT v1/v2 &amp; Jarvis quality throttling and raising PhotoQuality floor to 4096px). [Toggle in Settings: Live] |
| **Lossless zero-reencode video passthrough** | Keeps original video quality via zero-reencode passthrough (safe 24.5 MB anti-drop ceiling) and forces IS_HD high-bitrate encoding for larger videos so uploads stay crisp without dropping. [Toggle in Settings: Live] |
| **Mark as read button in chat** | Adds a floating blue checkmark button in chat: tap to mark the conversation read locally without sending Seen, or long-press to confirm sending a remote Seen receipt while Hide read receipts is active. [Toggle in Settings: Live] |
| **Mark chats read locally when opened** | Marks conversations read locally on your phone (clearing bold text and badge counts) whenever Hide read receipts holds back Seen on chat open. [Toggle in Settings: Live] |
| **Markdown bold &amp; italic chat composer** | Adds Bold and Italic Unicode formatting actions to the text selection menu inside Messenger's composer. [Toggle in Settings: Live] |
| **Material You dynamic theme** | Re-tints Messenger's dark surfaces and Mig DarkColorScheme with your Android 12+ Material You Monet wallpaper palette (graceful tinted palette on API 26-30) with zero hot-path overhead. [Toggle in Settings: Live] |
| **MediaView one-tap HD saver** | Adds a floating HD download button inside Messenger's fullscreen media viewer to save original photos and videos directly to Download/Zaxor/Messenger/ without root. [Toggle in Settings: Live] |
| **Message action menu editor** | Filters unused long-press message actions by label right out of Messenger's action builder list to keep your menu clean and thumb-friendly. [Toggle in Settings: Live] |
| **Message follow-up reminder** | Schedules local follow-up reminder notifications (15m / 1h / 3h / Tomorrow 08:00) via a Liquid Glass sheet so you never forget important messages. [Toggle in Settings: Live] |
| **Messenger 120Hz display refresh lock** | Requests your chosen display refresh rate (60Hz, 90Hz, 120Hz, or Max) for Messenger windows with zero extra DEX hooks. [Toggle in Settings: Live] |
| **Messenger Aurora Settings Hub** | Adds the bilingual (Vietnamese/English) 'Messenger X0R' control hub inside Messenger Settings, optional ⚙ X0R quick pill on Chats, launcher dynamic shortcut, and zaxor-messenger://settings deep link with live search, Master Pause, CrashGuard safe mode, Message Log viewer, and JSON backup/restore.<br><sub>Options: Default settings language</sub> |
| **Messenger MobileConfig &amp; Internal Developer Lab** | Adds a live privacy-guarded MobileConfig / Quick Experiments (QE) in-memory hook bridge, flag scanner, override studio, curated hidden Messenger presets, and structural Internal Developer Activity launcher inside Messenger X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Messenger True Black OLED Surface** | Applies pure #000000 AMOLED backgrounds, status bar, and navigation bar in Dark Mode at the Activity window layer with zero hot-path Context.getColor CPU overhead. [Toggle in Settings: Live] |
| **Messenger side-by-side clone package** | Renames Messenger's package name, providers, permissions, shortcuts, and self-targeted intents so a second independent Messenger copy installs cleanly beside stock Messenger. [Opt-in]<br><sub>Options: Cloned package name, Cloned app label</sub> |
| **Meta One &amp; hidden features unlocker** | Unlocks hidden Messenger features and Meta One paywall surfaces (Branded Chat Themes, native Accent Color, per-chat Fonts, Early Access, Quicksnap, Third-Party Chats, Custom Reactions, Status Pog) with quick-launchers in X0R Hub. [Toggle in Settings: Live] |
| **Meta One custom app icons switcher** | Unlocks all 7 built-in Meta One custom launcher icons (Classic Blue, Vaporwave, Fab, Chill, Lovely, Fierce, Dreamy) plus Default, blocks background auto-revert, and adds a live switcher in X0R Settings. [Toggle in Settings: Live] |
| **MicroG &amp; GmsCore push routing** | Routes Messenger push notifications cleanly through MicroG / GmsCore on Huawei and de-Googled devices without Google Play Services. [Packaging option] |
| **Mini Chat rotation &amp; detach guard** | Clamps floating Chat Head / Mini Chat coordinates inside current screen bounds after portrait-landscape rotation or foldable resize, and automatically clears saved overlay state on window detach. [Toggle in Settings: Live] |
| **Multi-photo to PDF bundler** | Combines multiple receipt or document photos into a single crisp on-device PDF file before sharing into Messenger. [Toggle in Settings: Live] |
| **Multi-select batch message unsend** | Populates the neutral 'Pick more' action in Messenger's Unsend dialog so you can select and unsend multiple own messages in one batch. [Toggle in Settings: Live] |
| **Native Android system emoji renderer** | Renders emoji using your phone's native system emoji font instead of Meta's bundled emoji while keeping Messenger's Like thumb intact. [Toggle in Settings: Restart] |
| **Native camera &amp; longer Story bridge** | Adds a quick native system camera launcher for sharper photos/videos and raises client-side Story video duration ceilings. [Toggle in Settings: Live] |
| **Native floating tab bar** | Enables Messenger's built-in floating pill navigation bar and overlay container using structural M4TabNavigationFragment discovery (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **On-device local read-state sync** | Clears bold unread indicators and unread badge counts locally on your phone when tapping Mark as read without notifying the sender, persisting across restarts and resetting on new messages or Mark as unread. [Toggle in Settings: Live] |
| **On-device storage &amp; chat insights** | Runs a 100% offline local scan breaking down cached photos, videos, voice notes, and temporary files with zero telemetry. [Toggle in Settings: Live] |
| **One-tap ghost eye switch** | Adds a one-tap quick toggle inside Messenger Aurora to switch instantly between Ghost Read (hiding Seen) and normal read receipts. [Toggle in Settings: Live] |
| **One-tap smart cache cleaner** | Measures Messenger's bloated image/video cache directories and reclaims storage in one tap via a Liquid Glass sheet while 100% preserving login and X0R Recalled Vault. [Toggle in Settings: Live] |
| **Open settings from logo &amp; menu** | Lets you long-press the top Chats wordmark or Menu header title to open the Messenger Aurora Control Hub directly. [Toggle in Settings: Live] |
| **Per-chat biometric vault lock** | Locks individual private conversations behind an opaque privacy curtain requiring biometric or device PIN verification before displaying messages. [Toggle in Settings: Live] |
| **Per-chat custom wallpaper** | Applies a custom local gallery image as a per-conversation chat wallpaper with an automatic dark readability scrim. [Toggle in Settings: Live] |
| **Per-contact private notes** | Saves encrypted-private on-device notes per conversation (phone numbers, addresses, birthdays, orders) via a Liquid Glass notepad sheet. [Toggle in Settings: Live] |
| **Phishing &amp; punycode link guard** | Inspects clicked URLs offline after unwrapping link shims and warns before opening Punycode (xn--), Cyrillic homographs, raw IP links, shorteners, or bank/Meta lookalike domains. [Toggle in Settings: Live] |
| **Pin inbox search bar permanently** | Keeps the full search bar at the top of your chat list instead of collapsing it into a toolbar icon (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Pin more chats locally** | Raises Messenger's pinned-conversation cap up to 20 chats locally and keeps overflow pinned chats ordered right below server pins (0 hardcoded MobileConfig IDs). [Toggle in Settings: Live] |
| **Pre-send photo anti-fraud watermark** | Stamps a customizable diagonal anti-theft / ID-verification watermark directly onto outgoing photos before send via a Liquid Glass Studio. [Toggle in Settings: Live] |
| **Preserve classic floating chat heads** | Prevents Messenger from demoting the chat notification channel importance to silent and automatically restores pop-ups unless lowered manually. [Toggle in Settings: Live] |
| **Prevent accidental pocket voice recordings** | Guards the composer microphone trigger against brief accidental brushes so you never send 1-second pocket audio clips. [Toggle in Settings: Live] |
| **Privacy anti-peep blur mode** | Applies a 1-tap Liquid Glass privacy blur shield over Messenger in public places or screen recordings with a 5-second tap-to-peek toggle. [Toggle in Settings: Live] |
| **Pure OLED black system bars** | Applies pure #000000 status and navigation bars on Messenger windows for seamless AMOLED and Liquid Glass immersion. [Toggle in Settings: Live] |
| **Purge Meta AI surfaces &amp; KillSwitches** | Suppresses Meta AI floating FAB, AI/MUSE tabs, toolbar entry, drawer shortcuts, @mention/slash AI suppliers, search hint promos, and dynamic Meta AI MobileConfig flags. [Toggle in Settings: Live / Restart for tabs] |
| **Quick macros &amp; slash commands** | Expands custom slash triggers (/stk, /dc, /calc 250000*4) inline in the chat composer and adds a Liquid Glass quick-reply snippet sheet. [Toggle in Settings: Live] |
| **Quicksnap Daily Replay Vault &amp; saver** | Automatically archives every received/viewed Quicksnap photo into a per-day vault (YYYY-MM-DD) so you can replay all photos from today or any past day and export them to Gallery. [Toggle in Settings: Live] |
| **Re-signed Meta trust &amp; family link bridge** | Restores self-certificate identity and push verification on re-signed Messenger builds and enables standard Android fallback launching for Threads and Instagram links. |
| **Recalled message vault (keep all unsent messages)** | Keeps recalled text, photos, videos, voice notes, stickers, files, and links visible in-chat with a crimson [Recalled] badge, restores inbox previews, and archives recalled items into a searchable on-device Vault Studio. [Toggle in Settings: Live] |
| **Repair chat-head inline video playback** | Uses TextureView over SurfaceView for videos in chat heads and Groot players to prevent black or stuck video frames (null-safe). [Toggle in Settings: Live] |
| **Scheduled message dispatch queue** | Queues timed local message dispatches with automatic clipboard staging and high-priority send reminders at your chosen time. [Toggle in Settings: Live] |
| **Scroll-position anchor lock** | Keeps your current reading position anchored when browsing older chat history so incoming messages never yank you back to the bottom. [Toggle in Settings: Live] |
| **Secure chat &amp; hide in Recents** | Applies FLAG_SECURE to Messenger activities to blank chat previews in Android Recents and block unauthorized screen capture. Conflict-aware with Allow screenshots. [Toggle in Settings: Live] |
| **See-through floating tab bar** | Applies configurable frosted translucency (30%-85%) to Messenger's floating tab bar fill, hairline border, and shadows while keeping active icons crisp. [Toggle in Settings: Live] |
| **Send any file attachment** | Unlocks Android's system document picker to attach and send arbitrary file formats (.zip, .pdf, .apk, .mp3, .docx) into Messenger chats. [Toggle in Settings: Live] |
| **Sender-folder media organizer** | Automatically saves downloaded photos and videos into per-sender subfolders under Download/Zaxor/Messenger for instant lookup. [Toggle in Settings: Live] |
| **Sensitive data leak guard (CCCD / Card / OTP)** | Detects payment card numbers (Luhn verified), 12-digit Vietnam CCCD IDs, and bank OTP codes offline in the chat composer before sending, with 1-tap redaction. [Toggle in Settings: Live] |
| **Shake-to-lock emergency shield** | Uses the phone's accelerometer to trigger the privacy blur shield instantly whenever you give your device a quick shake. [Toggle in Settings: Live] |
| **Shoulder-surf contact name mask** | Masks contact display names in inbox rows and chat headers behind neutral aliases for public privacy or screen recordings. [Toggle in Settings: Live] |
| **Show 40-character recovery code** | Restores the 40-character recovery code row inside end-to-end encrypted Message Storage settings (resolved dynamically from FRSC strings). [Toggle in Settings: Live] |
| **Silence Messenger in-app update prompts** | Suppresses Messenger's in-app Play Core update prompts so your patched installation runs without update nags. [Toggle in Settings: Live] |
| **Silent delivery receipt blocker** | Prevents Messenger from publishing /t_dr_batch delivery receipts after draining the batch safely (no queue pile-up). [Toggle in Settings: Live] |
| **Silent incoming call shield** | Silences incoming call ringing, vibration, and full-screen interruptions while preserving a quiet call notification. [Toggle in Settings: Live] |
| **Smart 24MB video compressor** | Calculates optimal video bitrates to compress large 4K clips cleanly beneath Messenger's 24MB upload ceiling while preserving crisp detail. [Toggle in Settings: Live] |
| **Smart auto-reply &amp; quiet mode** | Automatically replies to incoming messages matching your keyword rules or active Quiet Mode schedule via standard Android RemoteInput direct-reply with per-thread cooldown and anti-loop protection. [Toggle in Settings: Live] |
| **Smart bank &amp; parcel extractor** | Automatically detects bank account numbers and courier parcel tracking IDs in chat messages for effortless one-tap copying. [Toggle in Settings: Live] |
| **Smart call &amp; group noise shield** | Combines VIP keyword-only group alert filtering, stranger/spam call shielding, and automatic Bluetooth/gaming busy replies via individual Hub switches. [Toggle in Settings: Live] |
| **Smart text formatter &amp; splitter** | Formats numbered bullet lists and cleanly splits overly long text messages into readable chunks before sending. [Toggle in Settings: Live] |
| **Stealth contact avatar privacy mask** | Hides contact profile pictures in the inbox and chat headers for public-space privacy or clean screen recordings. [Toggle in Settings: Live] |
| **Stealth typing status blocker** | Prevents others from seeing 'Typing...' in both regular and E2EE MSYS conversations. [Toggle in Settings: Live] |
| **Stop MQTT telemetry** | Drops MQTT telemetry topics (/mqtt_health_stats, /fbns_exp_logging, /t_rtc_log) and switches health keepalives to plain pings. [Toggle in Settings: Live] |
| **Stop Meta PhoneID sync** | Stops cross-app Meta PhoneID package enumeration and ordered broadcasts between Meta apps. [Toggle in Settings: Live] |
| **Stories &amp; avatar geometry studio** | Bundles slim Story ring strokes, compact Stories &amp; Notes tray height, squircle contact avatars, ghost action buttons, and custom tab icon tinting. [Toggle in Settings: Live] |
| **Story auto-loop replay** | Continuously loops video Stories smoothly until you manually tap or swipe to the next Story. [Toggle in Settings: Live] |
| **Story freeze at end** | Holds the current Story on screen when its timer completes instead of auto-advancing to the next person, while preserving manual taps and swipes. [Toggle in Settings: Live] |
| **Stranger first-send confirmation guard** | Guards the first outgoing message to non-friend contacts behind an explicit confirmation step to prevent accidental sends. [Toggle in Settings: Live] |
| **Strip AI sticker creation tools** | Hides AI-generated sticker tabs and GenAI sticker suggestion rows in the sticker tray. [Toggle in Settings: Restart] |
| **Strip Messenger inbox sponsor units** | Filters sponsored ad threads (AdContextData) directly out of the Messenger inbox list on Messenger 588/589+. [Toggle in Settings: Live] |
| **Strip Meta ad-attribution parameters** | Removes extended Meta ad-attribution query parameters (mibextid, sfnsn, fb_source, fb_action_ids, __cft__, __tn__, ref) from outbound links. [Toggle in Settings: Live] |
| **Strip Stories bottom navigation tab** | Removes the Stories tab from Messenger's bottom navigation bar. [Toggle in Settings: Restart] |
| **Strip in-thread sponsor promos** | Hides QuickPromotion banners inside open conversations. [Toggle in Settings: Restart] |
| **Strip inbox promo banners** | Hides QuickPromotion banners in your Messenger thread list. [Toggle in Settings: Restart] |
| **Strip photo GPS &amp; EXIF before send** | Losslessly strips GPS coordinates, camera make/model, serial number, timestamps, IPTC, and XMP metadata from JPEG photos before sending while preserving image pixels and orientation. [Toggle in Settings: Live] |
| **Suppress Reels &amp; Watch tab badges** | Suppresses Reels and Watch promotional badges and notification dots across navigation tabs and inbox surfaces. [Toggle in Settings: Live] |
| **Swipe between bottom tabs** | Wraps Messenger's main tab host so you can swipe left and right cleanly across bottom navigation tabs while respecting horizontal Stories carousels. [Toggle in Settings: Live] |
| **Tasker &amp; automation broadcast bridge** | Emits opt-in local Android broadcasts for VIP messages and call events so power users can build Tasker or MacroDroid automations (Zero PII by default). [Toggle in Settings: Live] |
| **Thread time-machine jump** | Adds a one-tap jump to the oldest loaded message in the active conversation without endless manual scrolling. [Toggle in Settings: Live] |
| **Translucent blurred chat bars** | Upgrades the in-chat header and floating composer into live GPU-refractive iOS 27.3 RC Liquid Glass on Android 12+ with multi-layer specular frosted glass fallback on Android 8-11. [Toggle in Settings: Live] |
| **Typing indicator in chat list** | Shows 'typing...' directly over a conversation's last message in your inbox list without opening the chat (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Universal view-once composer** | Enables the View-Once ephemeral photo capability across all chats where Messenger normally hides the option. [Toggle in Settings: Live] |
| **Unread mentions &amp; links digest** | Extracts @mentions, web URLs, and monetary amounts from long unread group threads into a concise Liquid Glass digest. [Toggle in Settings: Live] |
| **Use system or custom font** | Replaces Meta's bundled Optimistic and Roboto typefaces across Messenger's layout, repository, Roboto loader, and composer EditText with your system or custom .ttf/.otf font. [Toggle in Settings: Restart] |
| **VIP contact presence radar** | Tracks locally chosen VIP contacts and logs their latest observed activity with cooldown-protected alerts. [Toggle in Settings: Live] |
| **Vault HTML evidence exporter (Print PDF)** | Exports your Recalled Message Vault into a styled, XSS-safe, print-ready A4 .html evidence dossier under Download/Zaxor/Messenger/Exports/. [Toggle in Settings: Live] |
| **Vault retention &amp; auto-prune policy** | Configures automatic retention hygiene (Forever / 30 days / 90 days) for your local Recalled Message Vault via a Liquid Glass sheet. [Toggle in Settings: Live] |
| **Voice audio route lock** | Locks voice note playback to your chosen audio route (earpiece or speaker) to stop Messenger from suddenly switching to loudspeaker in public. [Toggle in Settings: Live] |
| **Voice message quick-save button** | Hooks Messenger's message More/context menu params so voice messages expose a direct non-root Save audio action into Music/Messenger. [Toggle in Settings: Live] |
| **Voice note offline transcriber** | Adds an on-device voice-to-text helper inside Messenger Aurora so you can read voice messages silently during meetings or classes. [Toggle in Settings: Live] |
| **Wrong-chat send warning guard** | Highlights sensitive work or family group chats with a warning accent and prompts before sending photos or files. [Toggle in Settings: Live] |
| **iOS 27 Dynamic Island Live Activity suite** | Adds a live ticking MM:SS ongoing-call island pill while multitasking plus an incoming Message Dynamic Island with inline RemoteInput ghost quick reply. [Toggle in Settings: Live] |
| **iOS 27 Liquid Glass PIN &amp; recall guard** | Provides a translucent circular iPhone-style Liquid Glass passcode keypad plus a local countdown reminder to unsend sensitive messages. [Toggle in Settings: Live] |
| **iOS 27 Liquid Glass bubbles &amp; reactions** | Upgrades chat message bubbles, long-press emoji reaction trays, inbox Story rings, and iOS 27 Taptic micro-haptics with translucent optical Liquid Glass polish. [Toggle in Settings: Live] |
| **iOS Liquid Glass incoming call island** | Renders a sleek frosted Dynamic Island pill below the display cutout for incoming Messenger calls with real caller avatar, spring entrance, and iOS Accept / Decline buttons. [Toggle in Settings: Live] |

---

## Netflix (com.netflix.mediaclient)

<img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="48" height="48" alt="">

**Supported versions:** `9.95.0 build 3 74836`

| Patch | Details |
|---|---|
| **120Hz Refresh, Thermal Governor &amp; Browse Typography** | Locks 120Hz refresh rate with thermal throttling governor, late-night grayscale browse filter, and custom browse typography scale. |
| **382 Hidden Genre Codes &amp; IMDb/TMDB** | Explores 382 secret Netflix micro-genre category codes offline with Surprise Me randomizer and 1-tap IMDb/TMDB/SubDL lookup. |
| **AV1, HDR10 &amp; Dolby Vision Unlocker** | Unlocks hardware AV1, HDR10, Dolby Vision, and AV1 HDR10+ profiles, plus 1-tap Force SDR and Cinema Stats HUD.<br><sub>Options: Enable AV1 codec, Enable HDR10, Enable Dolby Vision, +2 more</sub> |
| **Ad-Free Video &amp; Ad Break Skipper** | Skips pre-roll, mid-roll, and post-roll video ad breaks cleanly. |
| **Always-On Picture-in-Picture (PiP)** | Forces Picture-in-Picture mode to remain available across all titles and plans. |
| **Artwork Cache Cleaner &amp; Error 12001 Fix** | Symlink-safe artwork cache cleaner preserving DRM &amp; offline downloads, plus 1-tap Soft Reload for Error 12001. |
| **Auto-Select Default Profile** | Automatically selects your saved Netflix profile on app launch.<br><sub>Options: Cold launch only</sub> |
| **Background Audio Playback** | Keeps audio playing in the background with optional Auto-Pause on Screen Off. |
| **Block Promotional Push Alerts** | Blocks promotional push notifications and notification permission nag dialogs. |
| **Block UMA Promo &amp; Upsell Popups** | Suppresses server-pushed UMA promotional dialogs and subscription upsell popups.<br><sub>Options: Also block critical/blocking UMAs</sub> |
| **Bypass Forced Version Updates** | Bypasses forced version-upgrade walls and app expiration lockouts on patched builds. |
| **Cinema Loudness Boost, 5-Band EQ &amp; Channel Balance** | Hardware LoudnessEnhancer (+3..+15 dB), 5-Band Cinema EQ, Night DRC, stereo L/R balance, per-device DSP profiles, and Ear Health Guard.<br><sub>Options: Default volume boost gain (dB), Default Cinema DSP preset, Default stereo balance (%)</sub> |
| **Custom Subtitle Studio &amp; Dual Subs** | External .srt/.vtt and Dual Subtitles studio, [CC/SDH] noise cleaner, HyperOS anti-dim guard, and custom font/size/opacity.<br><sub>Options: Default subtitle color, Default subtitle font size (%), Default subtitle vertical bottom margin (%), +1 more</sub> |
| **Declutter Home Feed &amp; Anti-Spoiler Blur** | Filters noisy Home feed rows (Podcasts, Vertical Clips, Top 10/Coming Soon), deduplicates rows, applies local keyword blacklists, and adds Anti-Spoiler episode blur.<br><sub>Options: Hide top Billboard hero banner, Hide Coming Soon / Reminders / Trailers, Hide Top 10 rows, +2 more</sub> |
| **Default Fill-Screen Video Zoom** | Sets granular default video zoom (100%–135% and Fill-Screen crop-to-fill). |
| **Disable Player Pause Timeout** | Prevents the player from exiting back to browse after being paused for a long time. |
| **Disable Trailer &amp; Episode Autoplay** | Prevents automatic trailer and next-episode autoplay across browse and playback.<br><sub>Options: Stop preview autoplay, Stop next-episode autoplay</sub> |
| **Fail-Closed Biometric &amp; PIN Lock** | Secures Netflix profiles and watch history behind fail-closed BiometricPrompt and device PIN.<br><sub>Options: App Lock re-lock timeout</sub> |
| **Headphone Disconnect Auto-Pause** | Automatically pauses playback cleanly when wired or Bluetooth headphones disconnect. |
| **Hide Cluttered Player Buttons** | Selectively hides player overlay buttons (Moments, Cast, Lock, Report, Next Episode, Key Plays).<br><sub>Options: Hide Moments button, Hide Cast / Altcast button, Hide Lock button, +1 more</sub> |
| **Hide Household Verification Prompts** | Suppresses Netflix Household, misdetection, and travel verification prompts across CLCS interstitials and UMA alerts. |
| **Hide Netflix Games Rows** | Removes Netflix Games promotional shelves and cards from the Home feed. |
| **Hide Pause-Screen Ads** | Suppresses advertisements displayed when video playback is paused. |
| **Hide Play Store Rating Prompts** | Suppresses in-app Play Store review and rating prompt dialogs. |
| **Keep Screen Awake, Brightness &amp; Controls Timeout** | Sleep timer &amp; keep-awake, preserve system brightness, cinema night filter, custom controls timeout, and hide content advisory. |
| **MX Brightness/Volume Swipes, Seek &amp; Touch Lock** | Vertical brightness/volume swipes, horizontal swipe-to-seek, custom double-tap &amp; volume-key seek, and 1-tap child touch lock. |
| **Mask Device IDs, VPN &amp; Bluetooth** | Masks Android ID, WiFi MAC/SSID, carrier identifiers, VPN flags, and Bluetooth scan results.<br><sub>Options: Spoof Android ID, Zero Google Advertising ID (GAID), Minimize local network fingerprint, +6 more</sub> |
| **Mute Browse &amp; Home Trailers** | Keeps autoplaying browse and Home preview trailers muted by default. |
| **Netflix A/B Experiments &amp; Flag Lab** | Adds a Widevine-L1-safe, privacy-guarded FastProperty / A/B test in-memory hook bridge, flag scanner, override studio, curated playback/UI experiment presets, and internal Activity launcher inside Netflix X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Netflix Aurora Settings Hub** | Injects the Aurora v5.1 Spatial Glass Settings Hub (222+ languages, 1-Tap Scenarios, Safe Mode, Hook Health &amp; .kxprof Backup).<br><sub>Options: Default settings language</sub> |
| **Netflix Play Store update shield** | [Opt-In] • Bumps AndroidManifest versionCode by +10,000,000 so Google Play never silently overwrites your patched Netflix APK<br><sub>Options: versionCode offset</sub> |
| **Netflix custom app name** | [Opt-In] • Changes Netflix's launcher display label (default: Netflix Aurora) at patch time<br><sub>Options: App name</sub> |
| **Per-app SOCKS5 / HTTP proxy** | [1 Feature] • Routes Netflix OkHttp &amp; HttpURLConnection traffic through a live-configurable SOCKS5 or HTTP proxy (with optional auth) without system-wide VPN<br><sub>Options: Proxy protocol, Proxy host (optional), Proxy port (optional)</sub> |
| **Persistent 3.0x Playback Speed** | Expands playback speed range up to 3.0x and remembers your speed across episodes.<br><sub>Options: Default persistent playback speed</sub> |
| **Player Orientation &amp; System Rotation Lock** | Customizes player orientation lock (landscape/portrait/sensor) and respects Android system auto-rotate lock. |
| **Player Toolbox, A-B Loop, Bookmarks &amp; Downloads** | In-player Studio Toolbox with A-B loop, Anki export, scene timestamp bookmarks, surround offline downloads, and Smart Downloads blocker. |
| **Preferred Audio &amp; Clean Non-SDH Subs** | Persists your preferred audio and subtitle languages with automatic Clean Non-SDH track selection.<br><sub>Options: Preferred audio language, Preferred subtitle language</sub> |
| **Remove Unwanted Bottom Nav Tabs** | Hides unwanted bottom navigation bar tabs for a cleaner browse layout.<br><sub>Options: Hide Clips / Fast Laughs tab, Hide New &amp; Hot / Up Next tab, Hide Search tab, +2 more</sub> |
| **Sanitize Shared Tracking Links** | Strips trkid, shareUuid, and vlang tracking parameters from shared Netflix URLs.<br><sub>Options: Strip 2-letter locale path prefix</sub> |
| **Side-by-Side Netflix Clone Package** | [Opt-In] • Renames package ID (default: com.netflix.mediaclient.x0r) so patched Netflix installs beside stock Netflix.<br><sub>Options: Clone package name</sub> |
| **Skip 'Are You Still Watching?'** | Automatically dismisses 'Are you still watching?' idle prompts during binge sessions. |
| **Skip Startup Splash &amp; Tudum** | Skips the loud Netflix startup splash animation and Tudum intro sound. |
| **Smart Auto-Skip Intros &amp; Recaps** | Automatically taps Skip Intro, Skip Recap, and Skip Credits buttons during playback.<br><sub>Options: Skip intros, Skip recaps, Auto-play Next Episode immediately</sub> |
| **Split-Screen, Double-Back Exit &amp; Watchlist Notes** | Enables split-screen multi-window, double-back exit guard, haptic feedback silencer, and offline watchlist/episode notes. |
| **True-Black OLED Cinema Theme** | Remaps Netflix surfaces to true-black #000000 OLED backgrounds to save battery and eliminate gray glow.<br><sub>Options: Keep subtle elevated card contrast</sub> |
| **Uncapped Cellular Streaming Bitrate** | Removes the restrictive 600 kbps cellular bitrate ceiling with an optional manual cap (0.5–15 Mbps). |
| **Unlock Regional Catalog Languages** | Unlocks hidden regional audio and subtitle catalog tracks without requiring a VPN.<br><sub>Options: Default catalog locale</sub> |
| **Watch-Time Binge Guard &amp; Sparkline** | Tracks local 7-day watch-time sparklines and provides gentle binge-session and bedtime pacer alerts.<br><sub>Options: Watch-time reminder interval</sub> |
| **Zero-Telemetry &amp; Analytics Blocker** | Blocks Netflix telemetry beacons, AD_ID tracking, and background analytics.<br><sub>Options: Strip AD_ID &amp; Install Referrer permissions</sub> |
| **libkxguard.so Native Launch Guard** | Widevine-L1-safe clean-room native tamper bypass and 16 KB BTI/PAC launch guard. |

---

## Reddit (com.reddit.frontpage)

<img src="https://publicmetadata.co.uk/com.reddit.frontpage" width="48" height="48" alt="">

**Supported versions:** `2026.49.0`

| Patch | Details |
|---|---|
| **Reddit Accidental Pull-to-Refresh Guard** | Helps protect your reading position during long subreddit browsing sessions. [Toggle in Settings: Live] |
| **Reddit Anonymous Browsing Quick-Toggle** | Provides one-tap privacy focus and history minimization while browsing subreddits. [Toggle in Settings: Live] |
| **Reddit Anti-Phishing &amp; Punycode Guard** | Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Reddit. [Toggle in Settings: Live] |
| **Reddit Aurora Control Hub** | Installs the exclusive Aurora v6.0 Control Hub inside Reddit Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating. |
| **Reddit Auto-Expand &amp; Next-Parent Comment Jump** | Speeds up reading deep comment chains with quick parent-thread navigation. [Toggle in Settings: Live] |
| **Reddit AutoModerator Comment Collapser** | Automatically collapses pinned AutoModerator bot replies at the top of threads. [Toggle in Settings: Live] |
| **Reddit Awards &amp; Give Gold Button Declutter** | Cleans comment action bars by hiding extraneous Award and Give Gold prompts. [Toggle in Settings: Live] |
| **Reddit Bedtime Warm Dimmer** | Applies an adjustable warm night screen overlay inside Reddit to reduce eye strain. [Toggle in Settings: Live] |
| **Reddit Biometric Vault App Lock** | Protects Reddit behind an API 29+ BiometricPrompt &amp; device PIN curtain with fail-closed FLAG_SECURE protection. [Toggle in Settings: Live] |
| **Reddit Cellular Data GIF &amp; Video Auto-Mute** | Keeps feed videos quiet and light on data when browsing away from Wi-Fi. [Toggle in Settings: Live] |
| **Reddit Clean Media &amp; DASH Video Saver Helper** | Streamlines saving Reddit photos and audio-merged video clips cleanly. [Toggle in Settings: Live] |
| **Reddit Clean Share Link Tracker Remover** | Strips utm_source=share and user attribution tokens from shared Reddit URLs. [Toggle in Settings: Live] |
| **Reddit Collectible Avatar &amp; Hexagon Frame Declutter** | Streamlines comment threads by hiding distracting collectible hexagon frames. [Toggle in Settings: Live] |
| **Reddit Compact Card &amp; Monospace Code Reader** | Improves technical subreddit readability with cleaner spacing and high-contrast text. [Toggle in Settings: Live] |
| **Reddit Compact GIF &amp; Sticker Reply Declutter** | Keeps discussion threads scannable by reducing oversized GIF reply noise. [Toggle in Settings: Live] |
| **Reddit Custom Launcher Label** | Changes Reddit's launcher display name to a custom label. |
| **Reddit Double-Back Exit Confirmation** | Requires pressing Back twice within 2 seconds to prevent accidental exits in Reddit. [Toggle in Settings: Live] |
| **Reddit External Browser Redirect** | Bypasses Reddit WebBrowserActivity and opens sanitized links in your default browser. [Toggle in Settings: Live] |
| **Reddit Flip-to-Hide Panic Shield** | Placing your phone face-down instantly covers Reddit with an opaque black privacy veil. [Toggle in Settings: Live] |
| **Reddit High Refresh Rate Unlocker** | Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Reddit. [Toggle in Settings: Live] |
| **Reddit High-Contrast Link &amp; Quote OLED Readability** | Improves readability of web links and quoted blocks on pure black OLED displays. [Toggle in Settings: Live] |
| **Reddit Image Attribution Watermark Remover** | Strips saved image attribution banners so downloaded photos stay clean. [Toggle in Settings: Live] |
| **Reddit Join Community &amp; Crosspost Nag Hider** | Suppresses repetitive Join Community popups when opening shared links. [Toggle in Settings: Live] |
| **Reddit Keep Screen Awake Guard** | Prevents the display from sleeping while actively using Reddit. [Toggle in Settings: Live] |
| **Reddit Long-Form Post Reading Comfort Guard** | Pairs screen-awake comfort with high-contrast OLED readability for deep essays. [Toggle in Settings: Live] |
| **Reddit OLED Pure Black Canvas** | Applies a true #000000 pure black canvas and system bars in dark mode on Reddit. [Toggle in Settings: Live] |
| **Reddit Play Store Update Shield** | Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Reddit. |
| **Reddit Promoted Post Declutter** | Hides Promoted and sponsored feed cards across subreddits. [Toggle in Settings: Live] |
| **Reddit Quick Scroll-to-Top Ergonomics** | Enhances long-thread navigation ergonomics for fast return to the top post. [Toggle in Settings: Live] |
| **Reddit Recently Visited Sidebar Privacy Hider** | Keeps your navigation drawer private by hiding recently visited community trails. [Toggle in Settings: Live] |
| **Reddit Recents &amp; Screenshot Privacy Veil** | Applies FLAG_SECURE to blank Reddit previews in Android Recents and prevent unauthorized screen capture. [Toggle in Settings: Live] |
| **Reddit Recommended Subreddit &amp; AI Answers Hider** | Hides Because you visited recommendations and Reddit Answers AI cards. [Toggle in Settings: Live] |
| **Reddit Related Posts &amp; More-From-Community Hider** | Removes lengthy Related Posts and More From This Community footers under comments. [Toggle in Settings: Live] |
| **Reddit Shake-to-Report &amp; Rate-App Silencer** | Suppresses accidental shake-to-report prompts and app rating popups. [Toggle in Settings: Live] |
| **Reddit Side-by-Side Clone Package** | Renames package &amp; authorities to com.reddit.frontpage.x0r ('Reddit X0R') so you can install alongside stock Reddit. |
| **Reddit Spoiler &amp; Keyword Mute Shield** | Hides feed cards matching muted spoiler or unwanted topic keywords. [Toggle in Settings: Live] |
| **Reddit Telemetry &amp; Analytics Shield** | Suppresses background advertising-ID and analytics telemetry signals in Reddit. [Toggle in Settings: Live] |
| **Reddit Tracking Link Sanitizer** | Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Reddit. [Toggle in Settings: Live] |
| **Reddit Trending Today &amp; Live Chat Search Cleaner** | Removes distracting Trending Today carousels from the search page. [Toggle in Settings: Live] |
| **Reddit Upvote &amp; Comment Haptic Guard** | Provides quieter, battery-friendly interaction without repetitive vote vibrations. [Toggle in Settings: Live] |
| **Reddit Video Auto-Next &amp; Endless Watch Guard** | Stops video feeds from jumping into unrelated clips when you want to read comments. [Toggle in Settings: Live] |

---

## SoundCloud (com.soundcloud.android)

<img src="https://publicmetadata.co.uk/com.soundcloud.android" width="48" height="48" alt="">

**Supported versions:** `2026.12.04-release`

| Patch | Details |
|---|---|
| **SoundCloud Anti-Phishing &amp; Punycode Guard** | Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in SoundCloud. [Toggle in Settings: Live] |
| **SoundCloud Audio Volume Ceiling Guard** | Caps sudden loudness spikes between remixes and DJ sets to protect your ears. [Toggle in Settings: Live] |
| **SoundCloud Aurora Control Hub** | Installs the exclusive Aurora v6.0 Control Hub inside SoundCloud Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating. |
| **SoundCloud Bedtime Warm Dimmer** | Applies an adjustable warm night screen overlay inside SoundCloud to reduce eye strain. [Toggle in Settings: Live] |
| **SoundCloud Biometric Vault App Lock** | Protects SoundCloud behind an API 29+ BiometricPrompt &amp; device PIN curtain with fail-closed FLAG_SECURE protection. [Toggle in Settings: Live] |
| **SoundCloud Bluetooth &amp; Car Audio Stability Guard** | Maintains safe, consistent audio levels when connecting to Bluetooth or car stereos. [Toggle in Settings: Live] |
| **SoundCloud Canvas Loop &amp; OLED Battery Saver** | Prefers static artwork over looping background animations to save OLED battery. [Toggle in Settings: Live] |
| **SoundCloud Clean Track Share Link Sanitizer** | Strips si and ref tracking tokens from shared SoundCloud track links. [Toggle in Settings: Live] |
| **SoundCloud Consecutive Repost Noise Filter** | Reduces feed clutter when multiple accounts repost the same track back-to-back. [Toggle in Settings: Live] |
| **SoundCloud Cover Art &amp; Clean Track Metadata Copy** | Helps copy clean Artist - Title strings and high-res artwork without tracking params. [Toggle in Settings: Live] |
| **SoundCloud Custom Launcher Label** | Changes SoundCloud's launcher display name to a custom label. |
| **SoundCloud Dark-Room OLED Night Player** | Combines pure black player bars with gentle night dimmer comfort in dark rooms. [Toggle in Settings: Live] |
| **SoundCloud Double-Back Exit Confirmation** | Requires pressing Back twice within 2 seconds to prevent accidental exits in SoundCloud. [Toggle in Settings: Live] |
| **SoundCloud End-of-Playlist Station Guard** | Keeps listening focused on your chosen queue without unrelated auto-station jumps. [Toggle in Settings: Live] |
| **SoundCloud Fan-Powered Promo Banner Hider** | Clears promotional artist-support cards interrupting the playback screen. [Toggle in Settings: Live] |
| **SoundCloud Flip-to-Hide Panic Shield** | Placing your phone face-down instantly covers SoundCloud with an opaque black privacy veil. [Toggle in Settings: Live] |
| **SoundCloud Go+ &amp; Next Pro Banner Blocker** | Hooks SmallUpsellBanner to suppress Go+ and Next Pro checkout upsell banners. [Toggle in Settings: Live] |
| **SoundCloud Headphone Unplug Volume Safety Guard** | Caps sudden speaker output levels if headphones unplug unexpectedly. [Toggle in Settings: Live] |
| **SoundCloud High Refresh Rate Unlocker** | Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in SoundCloud. [Toggle in Settings: Live] |
| **SoundCloud Keep Screen Awake Guard** | Prevents the display from sleeping while actively using SoundCloud. [Toggle in Settings: Live] |
| **SoundCloud Merch &amp; Concert Ticket Banner Hider** | Hides promotional merch and ticket links inserted beneath track titles. [Toggle in Settings: Live] |
| **SoundCloud Mobile Data Preload Guard** | Helps prevent unnecessary background preload spikes while streaming on cellular data. [Toggle in Settings: Live] |
| **SoundCloud Multi-SDK Ad Blocker** | Hooks Amazon APS/DTB, Meta Audience Network, and Google AdMob interstitial activities. [Toggle in Settings: Live] |
| **SoundCloud OLED Mini-Player Battery Guard** | Pairs pure black player chrome with low-glare styling for extended listening sessions. [Toggle in Settings: Live] |
| **SoundCloud OLED Pure Black Canvas** | Applies a true #000000 pure black canvas and system bars in dark mode on SoundCloud. [Toggle in Settings: Live] |
| **SoundCloud Play Store Update Shield** | Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched SoundCloud. |
| **SoundCloud Queue-End Quiet Sleep Stop** | Supports distraction-free bedtime listening without unexpected autoplay switches. [Toggle in Settings: Live] |
| **SoundCloud Recents &amp; Screenshot Privacy Veil** | Applies FLAG_SECURE to blank SoundCloud previews in Android Recents and prevent unauthorized screen capture. [Toggle in Settings: Live] |
| **SoundCloud Related Tracks &amp; Fans-Also-Like Cleaner** | Reduces promotional related-track shelves below the active song screen. [Toggle in Settings: Live] |
| **SoundCloud Short Preview Snippet Guard** | Flags and helps skip 30-second Go+ preview snippets during playlist playback. [Toggle in Settings: Live] |
| **SoundCloud Side-by-Side Clone Package** | Renames package &amp; authorities to com.soundcloud.android.x0r ('SoundCloud X0R') so you can install alongside stock SoundCloud. |
| **SoundCloud Sleep Fade-Out Timer** | Provides a gentle sleep reminder and volume ceiling for late-night listening. [Toggle in Settings: Live] |
| **SoundCloud Stream Repost &amp; Station Declutter** | Hides repetitive repost cards and station upsell shelves in your Stream. [Toggle in Settings: Live] |
| **SoundCloud Telemetry &amp; Analytics Shield** | Suppresses background advertising-ID and analytics telemetry signals in SoundCloud. [Toggle in Settings: Live] |
| **SoundCloud Tracking Link Sanitizer** | Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in SoundCloud. [Toggle in Settings: Live] |
| **SoundCloud Up-Next Queue Go+ Upsell Hider** | Keeps the Up Next playback queue clean without Go+ upgrade banners. [Toggle in Settings: Live] |
| **SoundCloud Warm Night Audio Normalizer** | Smooths loudness jumps across user-uploaded remixes and DJ mixes. [Toggle in Settings: Live] |
| **SoundCloud Waveform Comment Overlay Hider** | Keeps the player waveform clean by hiding floating timed comment bubbles. [Toggle in Settings: Live] |
| **SoundCloud Who-to-Follow &amp; Trending Home Cleaner** | Keeps the home feed focused on your saved library and followed artists. [Toggle in Settings: Live] |

---

## Spotify (com.spotify.music)

<img src="https://publicmetadata.co.uk/com.spotify.music" width="48" height="48" alt="">

**Supported versions:** `9.2.8.2987`

| Patch | Details |
|---|---|
| **Android Auto &amp; Car Head Unit Bridge** | Expands SpotifyMediaBrowserService caller verification so patched and cloned Spotify builds work seamlessly on Android Auto, DHU, and Headunit Reloaded. |
| **Audio Clarity EQ, Sub-Bass Boost &amp; Stereo Balance** | Combines 5-Band Audio Clarity EQ, dedicated Sub-Bass Boost DSP (0–100%), and Stereo Balance / Single-Ear Mono downmix inside Aurora Hub. |
| **Audiophile DAC, A-B Loop, Shuffle+ &amp; Auto-Skipper** | Bundles Audiophile DAC/BT kHz telemetry, Track A-B Section Repeater, Fisher-Yates Queue Shuffler, Smart Track Auto-Skipper, and 1-tap Instant Blacklist inside Aurora Hub. |
| **Auto-Pause Shield, Multipoint Guard &amp; Focus Recovery** | Pauses on headphone disconnect, suppresses Bluetooth Multipoint pause/resume loops, and recovers playback after transient audio-focus interruptions. |
| **Biometric PIN Lock, Recents Shield &amp; Per-App Proxy** | Combines PBKDF2-HMAC-SHA256 PIN app lock, Recents FLAG_SECURE thumbnail privacy shield, and per-app HTTP/SOCKS5 proxy router — each toggleable inside Aurora Hub. |
| **Block playlist display ads &amp; ad telemetry** | Disables 19 verified Spotify flags for playlist display/HTML/sponsored-video ads, Premium upsell dialogs, and ComScore ad telemetry (live-toggleable in Aurora Hub). |
| **Chat, AI DJ, Jam &amp; Social Hidden Lab** | Bundles 5 independent hidden social/AI labs (AI DJ v2 &amp; Car Lossless, Free Jam Hosting &amp; Listen-Along, Direct Chat &amp; AI MiniChat, DJ Mixing &amp; AI Playlist, Curator Stats/Listening Party/Comments) — each toggleable individually inside Aurora Hub. [Off by default] |
| **Clean Spotify tracking share URLs** | Removes tracking parameters (si, utm_*, context) from Spotify links you share or copy. |
| **Custom Accent Studio, Vinyl DSP &amp; RoundyUI** | Bundles live Custom Accent Color Studio, Vinyl Pitch &amp; Slowed+Reverb DSP, and RoundyUI soft-corner outline polish — each toggleable inside Aurora Hub. |
| **Custom Spotify app name** | Changes Spotify's launcher display label (e.g. Spotify Aurora) so patched or cloned installs stand out cleanly.<br><sub>Options: Custom app display name</sub> |
| **Disable Canvas video loops** | Disables Spotify's Canvas background video loops to keep static album art, save battery and cut mobile data usage (live-toggleable in Aurora Hub). |
| **Disable Smart Shuffle defaults &amp; upsells** | Prevents Smart Shuffle from being forced as default on Liked Songs and playlists and suppresses shuffle upsells (live-toggleable in Aurora Hub). |
| **Driving HUD &amp; Compact Now-Playing Ticker** | Provides a floating big-button high-contrast Driving/Desk HUD with landscape lock plus an optional compact Now-Playing status ticker. |
| **Ear Health Guard &amp; Low-Battery Eco Mode** | Enforces a configurable safe headphone volume ceiling and activates Low-Battery Eco playback mode below 15% battery. |
| **Enable third-party &amp; MIUI launcher widgets** | Forces media-provider widget access and MIUI dynamic widget flags on to fix blank or unresponsive widgets on custom launchers. |
| **Force internal audio capture policy (DSP / EQ)** | Clamps Spotify's AudioAttributes capture policy to ALLOW_CAPTURE_BY_ALL so RootlessJamesDSP and external EQ apps can process playback non-root. |
| **Hide Create (+) navigation entry** | Turns off Spotify's Create (+) navigation entry flags for a cleaner bottom navigation bar (live-toggleable in Aurora Hub). |
| **Hide Home/Browse Brand Ads, Promos &amp; Watch Feed** | Filters BrandAds, PromotionV1/V3, Banners, CTAs, WatchFeed, Stories &amp; video carousels out of Home and Browse via zero-reflection ProtobufList filter. |
| **Hide audiobooks upsell &amp; podcast hero shelves** | Hides locked audiobook prompt strings and oversized Podcast Hero carousels from the Home feed (live-toggleable in Aurora Hub). |
| **Hide concerts, merch &amp; live-event clutter** | Hides concert campaigns, live-event shelves and merch prompts on Home and artist context menus (live-toggleable in Aurora Hub). |
| **Keep Screen Awake on Lyrics &amp; LRCLIB Fetcher** | Keeps screen awake on Lyrics, enables multi-language/car-player lyrics flags, and adds an open LRCLIB.net synced lyrics fetcher inside Aurora Hub. |
| **LAN Streamer, Songlink, Pomodoro &amp; HD Saver** | Bundles LAN/NAS personal audio server streaming, Cross-Platform Songlink/YouTube Music converter, Focus Pomodoro timer, and HD track metadata snapshot saver inside Aurora Hub. |
| **Listening Stats, Mini Wrapped &amp; Session M3U Backup** | Tracks offline listening time, bedtime curfew, live Top-Artists Mini Wrapped, and 1-tap session .M3U queue backup (zero telemetry). |
| **Local Quick-Pins Dock &amp; Double-Back Exit Guard** | Combines the on-device Quick-Pins launcher dock with Double-Back accidental exit guard — each toggleable inside Aurora Hub. |
| **Lyrics .LRC Exporter &amp; Custom Speed Studio** | Combines 1-tap full lyrics copy &amp; timed .lrc file export with live 0.5x–3.0x Music &amp; Podcast Speed Studio inside Aurora Hub. [Off by default] |
| **Mute heart &amp; UI touch haptics** | Turns off Spotify's heart-button haptic vibration flag for quieter tactile operation (live-toggleable in Aurora Hub). |
| **Native Home feed pull-to-refresh** | Turns on Spotify's built-in pull-to-refresh on the Home feed (live-toggleable in Aurora Hub). |
| **Now Playing Touch Lock, Scroll Lock &amp; Shake Gestures** | Combines Now Playing Touch Lock &amp; volume-key skip, Vertical Scroll Lock, and pocket-safe Shake-to-Skip accelerometer gestures — each toggleable inside Aurora Hub. |
| **OLED Bedtime Veil &amp; 120Hz Smooth Scroll Lock** | Combines hardware warm blue-light bedtime veil / extra-dim overlay with 90Hz/120Hz smooth refresh-rate lock — each toggleable inside Aurora Hub. |
| **Per-Device Audio &amp; Day/Night Profile Scheduler** | Saves per-device Bluetooth/wired volume profiles and runs automatic Day/Night audio &amp; bedtime veil scheduling (22:00–06:00). |
| **Playback, Karaoke &amp; AutoMix Hidden Lab** | Bundles 4 independent hidden audio labs (Karaoke Vocal Removal, Speed v2/Queue/Fade/EQ, AI AutoMix/Crossfade/Remote EQ, Beat-Matched Repeat &amp; Pro Queue) — each toggleable individually inside Aurora Hub. [Off by default] |
| **Restore Spotify APK Signature &amp; Update Guard** | Restores Spotify's official signing certificate for self-package signature checks on re-signed builds (fixing blank Home &amp; auth errors) and adds update nag guard. |
| **Smart Sleep Timer Pro &amp; Fade-In Morning Alarm** | Combines countdown Sleep Timer Pro (20s fade-out + shake extend) with a Gentle Fade-In Morning Wake Alarm — each toggleable inside Aurora Hub. |
| **Smart audio-ad automatic volume mute** | Automatically mutes media volume whenever a server-injected audio ad plays and restores volume immediately when real music resumes (live-toggleable in Aurora Hub). |
| **Spotify Aurora Settings Hub** | Installs the in-app Aurora v6.0 Spatial Glass Control Hub, 1-tap Restart Spotify button, draggable floating Aurora pill, CrashGuard Safe Mode, redacted diagnostics, .kxprof backup, and live isApplied feature registry for Spotify.<br><sub>Options: Default settings language</sub> |
| **Spotify Remote Config &amp; Flag Explorer** | Adds a live privacy-guarded Remote Config / Properties in-memory hook bridge, flag scanner, override studio, curated client experiment presets, and internal Activity launcher inside Spotify X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Spotify clone package** | Installs the patched Spotify beside the stock app under a different package name. |
| **Strip Premium tab &amp; upgrade banners** | Turns off Spotify's Premium bottom-navigation tab and Premium marketing entry flags (live-toggleable in Aurora Hub). |
| **Suppress Player Upsells &amp; Block Video Ad Pre-Cache** | Turns off Now Playing promo badges, membership/paid-podcast banners, contextual upsells, and background video ad pre-caching — each toggleable inside Aurora Hub. |
| **Suppress Spotify in-app promo modals** | Stops Spotify's in-app message platform (upsell/promo popups, banners, bottom sheets) from showing. |
| **Track Notes, Podcast Bookmarks &amp; Anki Flashcards** | 100% offline vault inside Aurora Hub for track notes, timestamped podcast/audiobook bookmarks, and Anki-ready language study flashcards (.CSV). |
| **True Black OLED Audio Surface** | Replaces Spotify's #121212 dark backgrounds with true black. |
| **Ultra-Lite Image Blocker &amp; Safe Cache Cleaner** | Combines Coil3 Data Saver image blocking with a 1-tap safe offline cache cleaner (keeps downloaded Premium music intact) — each toggleable inside Aurora Hub. |
| **Unlock Library 20-pin capacity** | Lets Your Library show and accept more pinned items than Spotify's default limit. |
| **Video, Lyrics &amp; Transcripts Hidden Lab** | Bundles 3 independent hidden media labs (Podcast Transcripts &amp; Video PiP, Music Videos &amp; Full-Length Switch, Multi-Language Lyrics/Stickers/Car Player) — each toggleable individually inside Aurora Hub. [Off by default] |
| **Visual, Snake Game, Import &amp; Debug Hidden Lab** | Bundles 5 independent hidden power labs (Cover Art Snake &amp; Gestures, Custom Icons/Dynamic Colors/Widget, Import Music/Group Blends/Filters, Smart Glasses &amp; WearOS, Internal Developer &amp; Debug Tools) — each toggleable individually inside Aurora Hub. [Off by default] |
| **Zero Advertising ID &amp; telemetry hygiene** | Returns a zeroed UUID and limit-ad-tracking=true from AdvertisingIdClient$Info when toggled on in Aurora Hub. |
| **Zero-wait Esperanto ad slot interceptor** | Intercepts all 4 Spotify Esperanto ad-slot RPCs (GetAds, CreateSlot, PrepareSlot, TriggerSlot) with clean empty responses (live-toggleable in Aurora Hub). |

---

## Threads (com.instagram.barcelona)

<img src="https://publicmetadata.co.uk/com.instagram.barcelona" width="48" height="48" alt="">

**Supported versions:** `458.0.0.54.164`

| Patch | Details |
|---|---|
| **Threads Accidental Double-Tap Like Guard** | Helps avoid accidental likes while scrolling one-handed through busy threads. [Toggle in Settings: Live] |
| **Threads Accidental Profile Swipe Guard** | Prevents stray horizontal gestures from jumping away from your active reading feed. [Toggle in Settings: Live] |
| **Threads Anti-Phishing &amp; Punycode Guard** | Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Threads. [Toggle in Settings: Live] |
| **Threads Aurora Control Hub** | Installs the exclusive Aurora v6.0 Control Hub inside Threads Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating. |
| **Threads Bedtime Warm Dimmer** | Applies an adjustable warm night screen overlay inside Threads to reduce eye strain. [Toggle in Settings: Live] |
| **Threads Biometric Vault App Lock** | Protects Threads behind an API 29+ BiometricPrompt &amp; device PIN curtain with fail-closed FLAG_SECURE protection. [Toggle in Settings: Live] |
| **Threads Composer &amp; Topic Starter Prompt Cleaner** | Trims inline topic-starter prompt cards for a cleaner chronological reading flow. [Toggle in Settings: Live] |
| **Threads Cross-App Promo &amp; Install Banner Hider** | Hooks XavFbInstallVariantActivity to block intrusive cross-app install promo screens. [Toggle in Settings: Live] |
| **Threads Custom Launcher Label** | Changes Threads's launcher display name to a custom label. |
| **Threads Double-Back Exit Confirmation** | Requires pressing Back twice within 2 seconds to prevent accidental exits in Threads. [Toggle in Settings: Live] |
| **Threads External Browser Redirect** | Bypasses ThreadsBrowserLiteActivity and CustomTabsActivity to open clean URLs in your default browser. [Toggle in Settings: Live] |
| **Threads Fediverse Onboarding Banner Hider** | Dismisses repetitive ActivityPub and Fediverse onboarding notices in the feed. [Toggle in Settings: Live] |
| **Threads Feed GIF &amp; Audio-On Clip Data Saver** | Reduces background data usage and prevents sudden sound from auto-playing feed clips. [Toggle in Settings: Live] |
| **Threads Flip-to-Hide Panic Shield** | Placing your phone face-down instantly covers Threads with an opaque black privacy veil. [Toggle in Settings: Live] |
| **Threads High Refresh Rate Unlocker** | Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Threads. [Toggle in Settings: Live] |
| **Threads High-Contrast Timestamp Readability** | Improves visibility of post timestamps and thread dates on dark OLED surfaces. [Toggle in Settings: Live] |
| **Threads High-Res Media, Carousel &amp; Voice Saver** | Provides clean high-resolution media and voice-note saving helpers in Threads. [Toggle in Settings: Live] |
| **Threads Home Tab Re-Tap Refresh Guard** | Helps preserve your reading spot when accidentally tapping the Home icon. [Toggle in Settings: Live] |
| **Threads In-App Instagram Redirect Guard** | Keeps browsing inside Threads instead of unexpectedly launching Instagram promos. [Toggle in Settings: Live] |
| **Threads Instagram Cross-Post Composer Banner Hider** | Hides repetitive Instagram cross-posting banners while composing new posts. [Toggle in Settings: Live] |
| **Threads Keep Screen Awake Guard** | Prevents the display from sleeping while actively using Threads. [Toggle in Settings: Live] |
| **Threads Meta Link Shim Unwrapper** | Unwraps l.threads.net and l.instagram.com redirect shims before opening links. [Toggle in Settings: Live] |
| **Threads OLED Pure Black Canvas** | Applies a true #000000 pure black canvas and system bars in dark mode on Threads. [Toggle in Settings: Live] |
| **Threads One-Tap Thread Unroll &amp; Full Copy** | Enables effortless text selection and copying across multi-reply author threads. [Toggle in Settings: Live] |
| **Threads Play Store Update Shield** | Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Threads. |
| **Threads Profile Bio Outbound Link Sanitizer** | Strips referral and attribution trackers from external profile bio links. [Toggle in Settings: Live] |
| **Threads Quiet Mentions &amp; Quote Badge Silencer** | Suppresses non-essential red notification dots on secondary navigation tabs. [Toggle in Settings: Live] |
| **Threads Quiet Reader Vanity Counter Hider** | Offers a calm reading experience without distracting like and repost counter noise. [Toggle in Settings: Live] |
| **Threads Recents &amp; Screenshot Privacy Veil** | Applies FLAG_SECURE to blank Threads previews in Android Recents and prevent unauthorized screen capture. [Toggle in Settings: Live] |
| **Threads Repost &amp; Quote Spam Declutter** | Cleans repetitive repost banners and follow-suggestion cards in the feed. [Toggle in Settings: Live] |
| **Threads Side-by-Side Clone Package** | Renames package &amp; authorities to com.instagram.barcelona.x0r ('Threads X0R') so you can install alongside stock Threads. |
| **Threads Similar Accounts Carousel Hider** | Removes Similar Accounts to Follow carousels inserted between timeline posts. [Toggle in Settings: Live] |
| **Threads Spam &amp; Recommended Reply Declutter** | Trims off-topic engagement-bait replies pushed under popular Threads posts. [Toggle in Settings: Live] |
| **Threads Spoiler &amp; Muted Keyword Shield** | Hides Threads posts containing muted spoiler or unwanted keywords. [Toggle in Settings: Live] |
| **Threads Sponsored &amp; Meta AI Declutter** | Hides sponsored feed insertions and Meta AI prompts across Threads. [Toggle in Settings: Live] |
| **Threads Suggested &amp; Engagement Bait Filter** | Filters algorithmic Suggested for you insertions to keep your feed focused. [Toggle in Settings: Live] |
| **Threads Telemetry &amp; Analytics Shield** | Suppresses background advertising-ID and analytics telemetry signals in Threads. [Toggle in Settings: Live] |
| **Threads Tracking Link Sanitizer** | Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Threads. [Toggle in Settings: Live] |
| **Threads xmt Tracking Parameter Sanitizer** | Removes xmt and igshid tracking parameters from outgoing and shared Threads URLs. [Toggle in Settings: Live] |

---

## Tinder (com.tinder)

<img src="https://publicmetadata.co.uk/com.tinder" width="48" height="48" alt="">

**Supported versions:** `17.46.1`

| Patch | Details |
|---|---|
| **Tinder Active Status &amp; Promo Banner Filter** | Hides repetitive active-status and boost notification banners. [Toggle in Settings: Live] |
| **Tinder Ad SDK Interstitial Blocker** | Hooks Meta Audience Network and Google Ad SDK activities to prevent fullscreen ad interruptions. [Toggle in Settings: Live] |
| **Tinder Anti-Phishing &amp; Punycode Guard** | Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Tinder. [Toggle in Settings: Live] |
| **Tinder Aurora Control Hub** | Installs the exclusive Aurora v6.0 Control Hub inside Tinder Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating. |
| **Tinder Battery-Friendly Foreground Refresh Guard** | Pairs OLED dark canvas with conservative foreground power ergonomics. [Toggle in Settings: Live] |
| **Tinder Bedtime Warm Dimmer** | Applies an adjustable warm night screen overlay inside Tinder to reduce eye strain. [Toggle in Settings: Live] |
| **Tinder Biometric Vault App Lock** | Protects Tinder behind an API 29+ BiometricPrompt &amp; device PIN curtain with fail-closed FLAG_SECURE protection. [Toggle in Settings: Live] |
| **Tinder Chat Crypto-Scam &amp; Link Guard** | Flags suspicious crypto, shortener, and Punycode phishing URLs offline. [Toggle in Settings: Live] |
| **Tinder Chat Super-Boost &amp; Read-Receipt Store Hider** | Clears Super Boost and Read Receipt purchase banners from the chat header. [Toggle in Settings: Live] |
| **Tinder Chat Text Copy &amp; Timestamp Clarity** | Improves text selection and message readability inside active match conversations. [Toggle in Settings: Live] |
| **Tinder Clean Swipe Card Badge Declutter** | Removes promotional overlay badges that obscure profile photos while swiping. [Toggle in Settings: Live] |
| **Tinder Custom Launcher Label** | Changes Tinder's launcher display name to a custom label. |
| **Tinder Disable Shake Feedback &amp; Loop Auto-Play** | Reduces background data and audio noise from auto-playing profile Loops. [Toggle in Settings: Live] |
| **Tinder Discreet Privacy App Title Guard** | Masks sensitive app titles in Recents alongside the privacy veil for discretion. [Toggle in Settings: Live] |
| **Tinder Double-Back Exit Confirmation** | Requires pressing Back twice within 2 seconds to prevent accidental exits in Tinder. [Toggle in Settings: Live] |
| **Tinder Empty Bio &amp; Spam Profile Filter** | Flags low-effort empty-bio profiles and spam external handle promotions. [Toggle in Settings: Live] |
| **Tinder Flip-to-Hide Panic Shield** | Placing your phone face-down instantly covers Tinder with an opaque black privacy veil. [Toggle in Settings: Live] |
| **Tinder Gold &amp; Platinum Upsell Card Hider** | Hides promotional Gold, Platinum, and Select upsell cards in the discovery stack. [Toggle in Settings: Live] |
| **Tinder High Refresh Rate Unlocker** | Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Tinder. [Toggle in Settings: Live] |
| **Tinder Instant App-Switcher Privacy Lock** | Tightens biometric privacy veil responsiveness when leaving Tinder. [Toggle in Settings: Live] |
| **Tinder Keep Screen Awake Guard** | Prevents the display from sleeping while actively using Tinder. [Toggle in Settings: Live] |
| **Tinder Match Confetti &amp; Heavy Animation Saver** | Keeps swiping fluid and cool by trimming heavy particle animations. [Toggle in Settings: Live] |
| **Tinder OLED Pure Black Canvas** | Applies a true #000000 pure black canvas and system bars in dark mode on Tinder. [Toggle in Settings: Live] |
| **Tinder Passport &amp; Swipe Night Event Banner Hider** | Clears promotional Tinder U, Passport, and Swipe Night event cards from home. [Toggle in Settings: Live] |
| **Tinder Photo Verify &amp; Social Link Nag Hider** | Hides repetitive prompts asking to link Spotify, Instagram, or verify again. [Toggle in Settings: Live] |
| **Tinder Play Store Update Shield** | Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Tinder. |
| **Tinder Private Chat Screen-Capture Guard** | Reinforces FLAG_SECURE privacy protection across sensitive match conversations. [Toggle in Settings: Live] |
| **Tinder Profile Anthem &amp; Audio Clip Auto-Mute** | Keeps browsing silent by preventing sudden profile anthem audio playback. [Toggle in Settings: Live] |
| **Tinder Quick Bio &amp; Chat Text Helper** | Makes profile bios and chat text selectable for instant one-tap translation. [Toggle in Settings: Live] |
| **Tinder Recents &amp; Screenshot Privacy Veil** | Applies FLAG_SECURE to blank Tinder previews in Android Recents and prevent unauthorized screen capture. [Toggle in Settings: Live] |
| **Tinder Side-by-Side Clone Package** | Renames package &amp; authorities to com.tinder.x0r ('Tinder X0R') so you can install alongside stock Tinder. |
| **Tinder Super-Like &amp; Boost Accidental Guard** | Helps prevent accidental taps on paid Boost and Super Like upsell prompts. [Toggle in Settings: Live] |
| **Tinder Telemetry &amp; Analytics Shield** | Suppresses background advertising-ID and analytics telemetry signals in Tinder. [Toggle in Settings: Live] |
| **Tinder Top Picks &amp; Explore Red Dot Silencer** | Suppresses distracting red badge dots on Top Picks and Explore navigation tabs. [Toggle in Settings: Live] |
| **Tinder Tracking Link Sanitizer** | Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Tinder. [Toggle in Settings: Live] |
| **Tinder Unmatch &amp; Accidental Action Guard** | Adds extra care around destructive chat and accidental exit gestures. [Toggle in Settings: Live] |
| **Tinder Video Profile Audio Silence Guard** | Ensures short video clips inside user profiles stay muted by default. [Toggle in Settings: Live] |
| **Tinder Who-Likes-You Blurred Teaser Hider** | Cleans the top of the match list by hiding blurred paywall teaser banners. [Toggle in Settings: Live] |

---

## Waze (com.waze)

<img src="https://publicmetadata.co.uk/com.waze" width="48" height="48" alt="">

**Supported versions:** `5.29.5.0`

| Patch | Details |
|---|---|
| **Waze 120Hz Map Panning &amp; Pinch-Zoom Smoothness** | Locks peak display refresh rate while panning routes and inspecting junctions. [Toggle in Settings: Live] |
| **Waze Anti-Phishing &amp; Punycode Guard** | Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Waze. [Toggle in Settings: Live] |
| **Waze Aurora Control Hub** | Installs the exclusive Aurora v6.0 Control Hub inside Waze Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating. |
| **Waze Bedtime Warm Dimmer** | Applies an adjustable warm night screen overlay inside Waze to reduce eye strain. [Toggle in Settings: Live] |
| **Waze Biometric Vault App Lock** | Protects Waze behind an API 29+ BiometricPrompt &amp; device PIN curtain with fail-closed FLAG_SECURE protection. [Toggle in Settings: Live] |
| **Waze Charging &amp; Sun-Exposure Heat Alert** | Monitors battery heat during long daytime drives to protect phone health. [Toggle in Settings: Live] |
| **Waze Clean ETA Share Link Sanitizer** | Strips unnecessary tracking query parameters when sharing ETA links with family. [Toggle in Settings: Live] |
| **Waze Cockpit Speedometer &amp; Windshield HUD Mode** | Enhances night driving readability with high-contrast OLED cockpit ergonomics. [Toggle in Settings: Live] |
| **Waze Custom Launcher Label** | Changes Waze's launcher display name to a custom label. |
| **Waze Dashboard Thermal Safety Monitor** | Passively monitors battery temperature and warns if dashboard heat exceeds 43°C. [Toggle in Settings: Live] |
| **Waze Day/Night Auto-Brightness Comfort Boost** | Balances crisp daytime visibility with glare-free nighttime OLED dimming. [Toggle in Settings: Live] |
| **Waze Double-Back Exit Confirmation** | Requires pressing Back twice within 2 seconds to prevent accidental exits in Waze. [Toggle in Settings: Live] |
| **Waze External Browser Redirect** | Bypasses Waze InternalWebBrowser and opens sanitized links in your default browser. [Toggle in Settings: Live] |
| **Waze Flip-to-Hide Panic Shield** | Placing your phone face-down instantly covers Waze with an opaque black privacy veil. [Toggle in Settings: Live] |
| **Waze Floating Audio App Banner Cleaner** | Keeps the map viewport clean if you prefer controlling music from your car. [Toggle in Settings: Live] |
| **Waze High Refresh Rate Unlocker** | Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Waze. [Toggle in Settings: Live] |
| **Waze High-Visibility Night Route Ergonomics** | Combines OLED dark chrome with crisp contrast to reduce eye fatigue on highways. [Toggle in Settings: Live] |
| **Waze Highway Long-Drive OLED Anti-Burn-In Dimmer** | Applies subtle low-glare dimming to protect OLED screens during multi-hour trips. [Toggle in Settings: Live] |
| **Waze Inbox Offers &amp; Promo Badge Silencer** | Suppresses unread promotional offer badges inside the Waze side menu. [Toggle in Settings: Live] |
| **Waze Keep Screen Awake Guard** | Prevents the display from sleeping while actively using Waze. [Toggle in Settings: Live] |
| **Waze Low-Battery Auto-OLED Saver (&lt;20%)** | Protects remaining battery on long drives by prioritizing dark OLED power saving. [Toggle in Settings: Live] |
| **Waze Map Mood-Avatar &amp; Report Nag Cleaner** | Reduces non-essential map popups so hazards, police, and traffic stay front and center. [Toggle in Settings: Live] |
| **Waze Navigation Voice Clarity &amp; Music Guard** | Helps keep turn-by-turn voice prompts audible alongside music apps. [Toggle in Settings: Live] |
| **Waze OLED Pure Black Canvas** | Applies a true #000000 pure black canvas and system bars in dark mode on Waze. [Toggle in Settings: Live] |
| **Waze Partner Brand &amp; Gas Promo Popup Hider** | Removes partner brand takeover banners and gas-station promotional popups. [Toggle in Settings: Live] |
| **Waze Passenger Input Convenience Guard** | Reduces UI friction when a passenger updates route destinations. [Toggle in Settings: Live] |
| **Waze Plan-a-Drive &amp; Calendar Sync Nag Hider** | Clears repetitive Plan a Drive and calendar sync reminder cards. [Toggle in Settings: Live] |
| **Waze Play Store Update Shield** | Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Waze. |
| **Waze Rating &amp; Feedback Nag Silencer** | Suppresses non-essential rating and feedback banners during active navigation. [Toggle in Settings: Live] |
| **Waze Recent Destinations Privacy Cleaner** | Reduces visual clutter and recent destination exposure on the search screen. [Toggle in Settings: Live] |
| **Waze Recents &amp; Screenshot Privacy Veil** | Applies FLAG_SECURE to blank Waze previews in Android Recents and prevent unauthorized screen capture. [Toggle in Settings: Live] |
| **Waze Side-by-Side Clone Package** | Renames package &amp; authorities to com.waze.x0r ('Waze X0R') so you can install alongside stock Waze. |
| **Waze Suggested Destination Popup Cleaner** | Prevents automatic suggested-destination cards from covering the search bar. [Toggle in Settings: Live] |
| **Waze Telemetry &amp; Analytics Shield** | Suppresses background advertising-ID and analytics telemetry signals in Waze. [Toggle in Settings: Live] |
| **Waze Tracking Link Sanitizer** | Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Waze. [Toggle in Settings: Live] |
| **Waze Tunnel &amp; Weak-GPS Overlay Clarity Guard** | Keeps the map unobstructed and awake when passing through tunnels with weak signal. [Toggle in Settings: Live] |
| **Waze Windshield Night Comfort Guard** | Applies anti-glare OLED dark chrome and warm night comfort for night driving. [Toggle in Settings: Live] |
| **Waze Zero-Speed Stop Ad &amp; Promoted Pin Hider** | Hides stop-light banner ads and sponsored promoted pin cards on the map. [Toggle in Settings: Live] |

---

## Zalo (com.zing.zalo)

<img src="https://publicmetadata.co.uk/com.zing.zalo" width="48" height="48" alt="">

**Supported versions:** `26.12.01`

| Patch | Details |
|---|---|
| **1-Tap Master Ghost Mode &amp; Private Presence** | Activates 1-Tap Master Ghost Mode (6 stealth shields), views stories anonymously, and browses contacts' online status privately. |
| **1-Tap Media, Story, ZVideo Saver &amp; Expired Access** | Adds 1-tap avatar, cover, Story, ZVideo, and HLS media downloads and keeps locally cached expired media accessible. |
| **4-Surface Wall &amp; Comment Google Photos Picker** | Enables picking images directly from Google Photos across QuickCommentView, FeedDetailsView, ImageCommentView, and UpdateStatusView. |
| **44.1kHz Studio Voice Notes, Speed &amp; .m4a Saver** | Upgrades voice messages to crisp 44.1kHz studio audio with persistent playback speed control and 1-tap .m4a audio export. |
| **5x2 Contacts Grid, Focus Reader &amp; Profile MP3 Music** | Expands search recent contacts to a dense 5x2 grid, adds distraction-free Chat Focus Reader mode, and restores Profile MP3 Music. |
| **Ad-Free Inbox, Timeline, Stories &amp; ZVideo Blocker** | Removes inbox ZInstant ads, timeline sponsored cards, Story/Community/Adtima offline ads, ZVideo ads, rolled-media/reaction promos, mutual-feed surveys, and fixed notification-restriction nag banners. |
| **Adaptive Launcher Icon Studio** | [15+ Presets] • 11 Adaptive Icons (incl. Black Classic &amp; Black Inverted) + Live Disguise Aliases (Notes, Calculator, Calendar &amp; optional Alternate App Name) + Custom Icon Import • Live switching in Aurora v5.0 Hub without re-patching<br><sub>Options: Custom icon: foreground, Custom icon: monochrome, Custom icon: notification, +3 more</sub> |
| **Anti-Recall Keeper &amp; Recalled Message Vault** | Keeps incoming recalled messages visible in-place with clean inline badges and archives them in a local searchable Recalled Message Vault with TXT/JSON export. |
| **Biometric App Lock &amp; Relock Grace Timer** | Secures Zalo &amp; private chats with fail-closed biometric/PIN authentication and configurable background relock grace intervals. |
| **Bottom Navigation Customizer &amp; Minimal Top Bar** | Hides and reorders Zalo bottom navigation tabs and streamlines the top bar for a cleaner workspace. |
| **Chat Ergonomics (Auto-Hide KB, Awake, 200-Select, Pin Jump)** | Auto-hides keyboard on scroll, keeps screen awake in chat, expands multi-select to 200 messages / 100 photos, and adds 1-tap pinned-message jump. |
| **Clean Search, Private DNS &amp; Block Update/Rating Nags** | Removes OA promos from global search, bypasses built-in DoH so Android Private DNS / AdGuard work, and blocks rating &amp; update popups. |
| **Configurable Backup Intervals &amp; Unlimited Media Age** | Unlocks 1h/3h/6h/12h native Drive backup intervals and removes cloud media backup age cutoffs. |
| **Confirm Before Call &amp; Hide Chat-List Call Button** | Adds a confirmation prompt before starting voice/video/group calls and hides accidental call-back buttons in the chat list. |
| **Confirm Send, Sticker Send &amp; Unfriend/Leave Guards** | Adds per-chat Confirm Send guard (with 60s grace unlock), double-tap Sticker send protection, and two-tap Unfriend / Leave-Group safety. |
| **Custom &amp; Per-Contact Notification Ringtones** | Sets custom global alert sounds and distinct per-contact notification tones so you recognize VIP messages instantly. |
| **Custom Chat Wallpaper &amp; High-Contrast Timestamps** | Applies custom per-chat wallpapers with legible WCAG AAA high-contrast message timestamps. |
| **Custom Disappearing Message TTL &amp; E2EE Everywhere** | Unlocks flexible disappearing message timers (10s–7d) and enables End-to-End Encryption controls across supported chats. |
| **Custom Reactions, Thanos Delete &amp; Disable Chat FX** | Unlocks custom &amp; native expanded chat reaction emojis, hides quick media heart/forward icons (opt-in), adds Thanos snap instant-delete animations, and disables distracting chat effects. |
| **Custom Typeface &amp; App Font Scale (89%–160%)** | Loads custom .ttf/.otf typefaces across Zalo and fine-tunes global interface typography scaling from 89% to 160%. |
| **Dynamic Accent Colors, Bubble Text &amp; Avatar Comet** | Personalizes header gradients, dynamic accent themes, 5-target chat text &amp; bubble colors, and animated avatar comet rings. |
| **EXIF Scrubber, CCCD Mosaic &amp; Local .kxv Vault** | Losslessly strips GPS/camera EXIF from shared photos, adds Privacy Mosaic &amp; CCCD Anti-Fraud Watermark Studio, and unlocks the Local Offline AES-256-GCM (.kxv) Vault with Decoy PIN. |
| **External Browser Links, Substring Copy &amp; Exact Time** | Opens chat links in your default external browser, unlocks partial substring &amp; zero-width-free text copy, and displays exact HH:mm:ss timestamps. |
| **Floating Mini Chat Heads &amp; Foldable Bounds Guard** | Enables touch-safe floating Mini Chat Heads, smart screen-edge clamping across rotations, and opt-in adaptive Dual-Pane split Messages layout on foldables &amp; tablets. |
| **Glass Inbox Filter Chips, Tags &amp; Work Labels** | Adds Liquid Glass inbox filter chips, custom color chat tags, and unlocks Comm4Work chat classification labels. |
| **Google Photos Picker Redirect** | [Opt-In] • Redirects Zalo's built-in Google Photos media picker &amp; queries manifest to a patched/cloned Google Photos package<br><sub>Options: Photos package name</sub> |
| **Hidden Zalo Client Features Lab (Undo, HTTP/3, CameraX, PDF)** | Adds 7 opt-in live toggles unlocking 40 verified hidden Zalo client flags: 10s Undo Delete, Floating Date, Realtime Inbox Preview, In-Chat Audio Player, MiniApp PDF, Native View Origin, HTTP/3 (QUIC), Modern CameraX, MediaPipe Face FX, Story Beauty, Friend Cleanup, E2EE Incognito, Clone Group, Account Data Export, Native TTS/STT (incl. E2EE), AI Vision OCR, CallStyle, and JPEG XL/HEIC. |
| **Hide zCloud, Birthday, Friend Cards, Tooltips &amp; Dots** | Strips friend recommendation cards, chat onboarding tooltips, zCloud upsell prompts, Birthday Hub banners, and Discovery red dots. |
| **Inbox Declutter (Hide Media, Business &amp; OA Boxes)** | Adds per-chat inbox privacy declutter, local chat highlight flags, compact inbox row layout, per-OA VN Bank/EVN allowlist, and hides Media, Business, OA &amp; zStyle boxes. |
| **Inline 8-Language Chat Translator &amp; Smart Auto-Reply** | Translates chat messages inline across 8 languages and runs schedule-linked auto-reply profiles (Driving/After-Work/Meeting/Weekend + VIP skip). |
| **Live Call Network Quality HUD &amp; Call Volume Boost** | Displays real-time Wi-Fi/4G/5G call signal/latency HUD during calls and boosts voice call earpiece/speaker volume cleanly. |
| **Live Media Info Inspector (EXIF, GPS &amp; HD Verdict)** | Inspects resolution, file size, compression quality, EXIF camera metadata, and GPS risk directly on chat photos and videos. |
| **Local Message Reminders &amp; Auto-Save Chat Drafts** | Schedules per-chat local follow-up reminders with zero cloud sync and automatically preserves unsent composer drafts. |
| **Lossless Full-Res Photos &amp; 1080p/60fps Video Upload** | Sends photos in uncompressed original resolution and forces maximum 1080p/60fps video upload bitrate. |
| **MicroG Dynamite Google Maps Location Bridge** | Routes Zalo's in-app location sharing map cleanly through 16KB-page-size crash-safe MicroG Dynamite Google Maps or an optional custom Google Maps API key (no MicroG required).<br><sub>Options: Custom Google Maps API key</sub> |
| **MicroG-RE Google Drive Backup &amp; OAuth Recovery** | Restores the hidden Google Drive backup UI, bridges Drive tokens &amp; OAuth consent cleanly through MicroG-RE, and bypasses Drive Contacts permission nags. |
| **My Cloud PIN Hide, 10-Chat Pinning &amp; Group Nicknames** | Unlocks My Cloud PIN protection, raises pinned-chat limit to 10, pins favorite chats at top of Share/Forward sheet, enables group nicknames, and adds quick chat header rename. |
| **Non-Root Fast Push Accelerator &amp; Keep-Alive** | Eliminates delayed Zalo messages on aggressive OEM ROMs with rate-budgeted FCM WakeLock, 15s reconnect cap, and clean Keep-Alive. |
| **Notification Quick Mark-Read, Promo &amp; Stranger Filter** | Adds 1-tap Mark as Read directly on notifications, silences OA promo blasts, and controls stranger message alerts. |
| **OLED Night Comfort Dimmer &amp; 120Hz Refresh Lock** | Adds a zero-overlay OLED night comfort &amp; warm amber dimmer plus 90/120/144Hz high refresh rate lock for silky scrolling. |
| **Offline HTML/TXT Chat History Exporter** | Exports complete Zalo conversation transcripts cleanly to offline HTML and plain-text archives via Android SAF. |
| **Offline VietQR Invoice, Bill Splitter &amp; Entity Studio** | Generates scannable VietQR Invoice PNG cards (45+ VN NAPAS banks, CRC-16), Group Bill Splitter, Multi-Photo A4 PDF Binder, Zero-Perm Calendar Meeting Extractor, and Chat Entity Extractor (VN STK/Phones/Couriers). |
| **On-Device Image OCR &amp; Offline QR Scanner** | Extracts Vietnamese/English text and scans QR / VietQR codes directly from chat images with zero cloud upload. |
| **Per-Chat Read-Only Composer Lock** | Locks the message input box on chosen announcement or work chats so you can read safely without accidental replies. |
| **Per-Contact Notes Vault &amp; Message Bookmarks** | Stores searchable offline CRM notes per contact, Group Focus Digest &amp; VN Money Tally, and unlimited local message bookmarks. |
| **PrismGlass AGSL Nav Dock, Chat &amp; Context Menu** | Renders clean-room Cauchy-dispersion PrismGlass refractive glass across the navigation dock, chat chrome, and conversation context menus, plus an opt-in Full-Bleed iOS 26 Floating Glass mode with live scrolling behind Search, Filter &amp; Dock. |
| **Punycode Anti-Phishing &amp; Link Redirect Sandbox** | Detects Punycode/IDN/VNeID/VN-Bank lookalike scam links with SSRF-safe HEAD preview, interactive redirect chain sandbox, and URL tracker stripping. |
| **Pure-Java 1:1 &amp; Group Voice/Video Call Recorder** | Records 1:1 and group voice/video calls cleanly in AAC/Opus/H.264/HEVC using 100% pure-Java MediaMuxer, plus per-contact Call Recordings history in the Messages long-press menu &amp; Chat Info filtered by incoming/outgoing direction and time-of-day slots. |
| **Recents Shield, Message Blur &amp; Lockscreen Redactor** | Blanks Zalo previews in Android Recents, adds 1-tap shoulder-surfing Message Privacy Blur, redacts lockscreen previews, and adds opt-in Protected Chat capture &amp; copy freedom. |
| **Rich Text Toolbar, Inline VN Calculator &amp; Quick Replies** | Adds Markdown/Rich Text toolbar (Aa), inline Vietnamese money/math calculator (=150k*3+30k + 1-tap VietQR), uncapped quick replies, and expandable input lines. |
| **Side-by-side app clone** | [Opt-In] • Isolated ARM64 Zalo clone package (com.zing.zalo.clone) with custom label so you can run a second account beside stock Zalo<br><sub>Options: Clone package name, Clone app name</sub> |
| **Stealth Read, Delivery &amp; Typing Receipt Shields** | Suppresses outbound Read/Delivery/Typing receipts with quick Hide-Seen &amp; Mark-Read buttons plus Read-Only Peek &amp; Pop chat preview. |
| **Sticker/GIF Saver, Hidden Packs &amp; Compact Tray** | Saves stickers &amp; GIFs, shares hidden sticker packs, disables sticker autoplay &amp; suggestion clutter, and compacts the sticker tray. |
| **Timeline Declutter (Stories, ZVideo, Autoplay &amp; Precache)** | Hides Stories bar, Feed Video section &amp; ZVideo tab, disables video autoplay and background precache reload, holds stories at end, and stops auto-sharing profile updates. |
| **True-Black OLED Static Theme** | [Opt-In] • Static resource-level True-Black #000000 dark mode backgrounds with subtly lifted sheets/bubbles and optional pure-black call screen |
| **VN Notification Rules, Quiet Schedule, History &amp; Cooldown** | Adds Work-Hours Quiet Schedule with VIP/call bypass, Vietnamese diacritic-insensitive alert rules, Group @All mute, 500-entry notification log, and burst cooldown. |
| **Video Call Rotation, Beauty &amp; Hide Ended Toast** | Unlocks smooth landscape video-call rotation, adds a clean-room GPU Bilateral Video Call Beauty Studio (6 presets, 5 live sliders, replaces Zalo's blotchy native blur for preview &amp; outgoing video), and silences intrusive Call-Ended toast banners. |
| **Video Call Speaker Volume Fix** | [Opt-In] • Hardware workaround re-applying speaker audio routing after video call connect for devices with low speaker volume |
| **Zalo Core &amp; Aurora Hub** | [11 Features] • ARM64 ELF64 Native Signature Fix • Aurora v5.1 Spatial Glass Hub (222+ langs, Dual When ON/OFF cards) • 1-Tap Smart Scenarios &amp; Undo • 1-Tap Safe Mode • Live Hook Health &amp; Crash Flight Recorder • Opt-In Aurora Update Radar • Portable .kxprof Backup • Safe Category-Scoped Cache Sweeper • Chat Media Cache Breakdown • Optional Dev Tools Menu<br><sub>Options: Feedback gateway URL</sub> |
| **Zalo custom app name** | [Opt-In] • Customizes Zalo's home-screen launcher display name (e.g. Zalo Aurora) without cloning the package<br><sub>Options: Launcher app name</sub> |
| **Zero-Telemetry, Background Trackers &amp; QoS Blocker** | Strips Advertising ID &amp; Firebase Crashlytics, silences background GPS/WebView/MainTab/Timeline/QoS trackers and ZaloSDK preload wakeups, and blocks Zalo QoS tracking endpoints. |

---
