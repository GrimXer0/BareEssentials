# Bare Essentials flavor R8 dead-code stripping rules.
# Tells R8 that removed features are permanently disabled so R8 can fold
# unreachable branches (Island, Duo, Status Glance, AOD, Wallpapers, Pixel Search,
# Notification Lighting, Smart Pixels, App Lock, etc.) out of bareRelease
# without modifying any upstream Kotlin files.

-assumevalues class com.sameerasw.essentials.data.repository.SettingsRepository {
    public boolean isIsland*() return false;
    public boolean isDuo*() return false;
    public boolean isStatusGlance*() return false;
    public boolean isAod*() return false;
    public boolean isLiveWallpaper*() return false;
    public boolean isPixelSearch*() return false;
    public boolean isFaceUnlock*() return false;
    public boolean isLockscreenShortcuts*() return false;
    public boolean isVolumeSteps*() return false;
    public boolean isAppVolume*() return false;
    public boolean isTextSnippets*() return false;
    public boolean isScreenshot*() return false;
    public boolean isBatteryNotification*() return false;
    public boolean isNotificationLighting*() return false;
    public boolean isSmartPixels*() return false;
    public boolean isAppLock*() return false;
    public boolean isAirSync*() return false;
    public boolean isDynamicNightLight*() return false;
    public boolean isSnooze*() return false;
    public boolean isScreenLockedSecurity*() return false;
    public boolean isFlashlightPulse*() return false;
    public boolean isCallVibration*() return false;
    public boolean isMapsPowerSaving*() return false;
    public boolean isPocketMode*() return false;
    public boolean isAmbientMusicGlance*() return false;
    public boolean isLinkPreview*() return false;
    public boolean isShutUp*() return false;
    public boolean isShakeForHelp*() return false;
}
