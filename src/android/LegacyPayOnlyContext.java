package xu.li.cordova.wechat;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;

/**
 * UAT 专用 {@link ContextWrapper}：当下单参数指定 {@code uat_wxpaymall_apppay_sdk=opensdk} 时，
 * 仅在 OpenSDK {@code PayNewPayEntryProbe} 探测微信 {@code :pay} 独立进程入口时抛出
 * {@link PackageManager.NameNotFoundException}，迫使正式版 OpenSDK 6.8.45+ 自动回退原生 legacy 主进程通道
 * （向前兼容存量 UAT 语义）。其余所有 {@link PackageManager} 查询（含验签、安装态检查、legacy 入口读取）
 * 原样透传给真实委托。
 */
final class LegacyPayOnlyContext extends ContextWrapper {

    private static final String WXAPP_PACKAGE_NAME = "com.tencent.mm";
    private static final String WX_PAY_PROCESS = "com.tencent.mm:pay";
    private static final String DEFAULT_PAY_ENTRY_SUFFIX = "WxpayAppPayEntryActivity";

    private final PackageManager maskedPackageManager;

    LegacyPayOnlyContext(Context base) {
        super(base);
        PackageManager realPm = base.getPackageManager();
        this.maskedPackageManager = realPm == null ? null : new MaskingPackageManager(realPm);
    }

    @Override
    public Context getApplicationContext() {
        return this;
    }

    @Override
    public PackageManager getPackageManager() {
        return maskedPackageManager != null ? maskedPackageManager : super.getPackageManager();
    }

    @SuppressWarnings({"deprecation", "unchecked"})
    private static final class MaskingPackageManager extends PackageManager {
        private final PackageManager delegate;

        MaskingPackageManager(PackageManager delegate) {
            this.delegate = delegate;
        }

        @Override
        public android.content.pm.PackageInfo getPackageInfo(java.lang.String arg0, int arg1) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getPackageInfo(arg0, arg1);
        }

        @Override
        public android.content.pm.PackageInfo getPackageInfo(android.content.pm.VersionedPackage arg0, int arg1) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getPackageInfo(arg0, arg1);
        }

        @Override
        public java.lang.String[] currentToCanonicalPackageNames(java.lang.String[] arg0) {
            return delegate.currentToCanonicalPackageNames(arg0);
        }

        @Override
        public java.lang.String[] canonicalToCurrentPackageNames(java.lang.String[] arg0) {
            return delegate.canonicalToCurrentPackageNames(arg0);
        }

        @Override
        public android.content.Intent getLaunchIntentForPackage(java.lang.String arg0) {
            return delegate.getLaunchIntentForPackage(arg0);
        }

        @Override
        public android.content.Intent getLeanbackLaunchIntentForPackage(java.lang.String arg0) {
            return delegate.getLeanbackLaunchIntentForPackage(arg0);
        }

        @Override
        public int[] getPackageGids(java.lang.String arg0) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getPackageGids(arg0);
        }

        @Override
        public int[] getPackageGids(java.lang.String arg0, int arg1) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getPackageGids(arg0, arg1);
        }

        @Override
        public int getPackageUid(java.lang.String arg0, int arg1) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getPackageUid(arg0, arg1);
        }

        @Override
        public android.content.pm.PermissionInfo getPermissionInfo(java.lang.String arg0, int arg1) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getPermissionInfo(arg0, arg1);
        }

        @Override
        public java.util.List<android.content.pm.PermissionInfo> queryPermissionsByGroup(java.lang.String arg0, int arg1) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.queryPermissionsByGroup(arg0, arg1);
        }

        @Override
        public android.content.pm.PermissionGroupInfo getPermissionGroupInfo(java.lang.String arg0, int arg1) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getPermissionGroupInfo(arg0, arg1);
        }

        @Override
        public java.util.List<android.content.pm.PermissionGroupInfo> getAllPermissionGroups(int arg0) {
            return delegate.getAllPermissionGroups(arg0);
        }

        @Override
        public android.content.pm.ApplicationInfo getApplicationInfo(java.lang.String arg0, int arg1) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getApplicationInfo(arg0, arg1);
        }

        @Override
        public android.content.pm.ActivityInfo getActivityInfo(android.content.ComponentName arg0, int arg1) throws android.content.pm.PackageManager.NameNotFoundException {
            if (arg0 != null && WXAPP_PACKAGE_NAME.equals(arg0.getPackageName())) {
                String cls = arg0.getClassName();
                if (cls != null && cls.endsWith(DEFAULT_PAY_ENTRY_SUFFIX)) {
                    throw new NameNotFoundException("Forced opensdk legacy by UAT: " + arg0);
                }
            }
            ActivityInfo info = delegate.getActivityInfo(arg0, arg1);
            if (arg0 != null && WXAPP_PACKAGE_NAME.equals(arg0.getPackageName())
                    && info != null && WX_PAY_PROCESS.equals(info.processName)) {
                throw new NameNotFoundException("Forced opensdk legacy (:pay) by UAT: " + arg0);
            }
            return info;
        }

        @Override
        public android.content.pm.ActivityInfo getReceiverInfo(android.content.ComponentName arg0, int arg1) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getReceiverInfo(arg0, arg1);
        }

        @Override
        public android.content.pm.ServiceInfo getServiceInfo(android.content.ComponentName arg0, int arg1) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getServiceInfo(arg0, arg1);
        }

        @Override
        public android.content.pm.ProviderInfo getProviderInfo(android.content.ComponentName arg0, int arg1) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getProviderInfo(arg0, arg1);
        }

        @Override
        public java.util.List<android.content.pm.PackageInfo> getInstalledPackages(int arg0) {
            return delegate.getInstalledPackages(arg0);
        }

        @Override
        public java.util.List<android.content.pm.PackageInfo> getPackagesHoldingPermissions(java.lang.String[] arg0, int arg1) {
            return delegate.getPackagesHoldingPermissions(arg0, arg1);
        }

        @Override
        public int checkPermission(java.lang.String arg0, java.lang.String arg1) {
            return delegate.checkPermission(arg0, arg1);
        }

        @Override
        public boolean isPermissionRevokedByPolicy(java.lang.String arg0, java.lang.String arg1) {
            return delegate.isPermissionRevokedByPolicy(arg0, arg1);
        }

        @Override
        public boolean addPermission(android.content.pm.PermissionInfo arg0) {
            return delegate.addPermission(arg0);
        }

        @Override
        public boolean addPermissionAsync(android.content.pm.PermissionInfo arg0) {
            return delegate.addPermissionAsync(arg0);
        }

        @Override
        public void removePermission(java.lang.String arg0) {
            delegate.removePermission(arg0);
        }

        @Override
        public int checkSignatures(java.lang.String arg0, java.lang.String arg1) {
            return delegate.checkSignatures(arg0, arg1);
        }

        @Override
        public int checkSignatures(int arg0, int arg1) {
            return delegate.checkSignatures(arg0, arg1);
        }

        @Override
        public java.lang.String[] getPackagesForUid(int arg0) {
            return delegate.getPackagesForUid(arg0);
        }

        @Override
        public java.lang.String getNameForUid(int arg0) {
            return delegate.getNameForUid(arg0);
        }

        @Override
        public java.util.List<android.content.pm.ApplicationInfo> getInstalledApplications(int arg0) {
            return delegate.getInstalledApplications(arg0);
        }

        @Override
        public boolean isInstantApp() {
            return delegate.isInstantApp();
        }

        @Override
        public boolean isInstantApp(java.lang.String arg0) {
            return delegate.isInstantApp(arg0);
        }

        @Override
        public int getInstantAppCookieMaxBytes() {
            return delegate.getInstantAppCookieMaxBytes();
        }

        @Override
        public byte[] getInstantAppCookie() {
            return delegate.getInstantAppCookie();
        }

        @Override
        public void clearInstantAppCookie() {
            delegate.clearInstantAppCookie();
        }

        @Override
        public void updateInstantAppCookie(byte[] arg0) {
            delegate.updateInstantAppCookie(arg0);
        }

        @Override
        public java.lang.String[] getSystemSharedLibraryNames() {
            return delegate.getSystemSharedLibraryNames();
        }

        @Override
        public java.util.List<android.content.pm.SharedLibraryInfo> getSharedLibraries(int arg0) {
            return delegate.getSharedLibraries(arg0);
        }

        @Override
        public android.content.pm.ChangedPackages getChangedPackages(int arg0) {
            return delegate.getChangedPackages(arg0);
        }

        @Override
        public android.content.pm.FeatureInfo[] getSystemAvailableFeatures() {
            return delegate.getSystemAvailableFeatures();
        }

        @Override
        public boolean hasSystemFeature(java.lang.String arg0) {
            return delegate.hasSystemFeature(arg0);
        }

        @Override
        public boolean hasSystemFeature(java.lang.String arg0, int arg1) {
            return delegate.hasSystemFeature(arg0, arg1);
        }

        @Override
        public android.content.pm.ResolveInfo resolveActivity(android.content.Intent arg0, int arg1) {
            return delegate.resolveActivity(arg0, arg1);
        }

        @Override
        public java.util.List<android.content.pm.ResolveInfo> queryIntentActivities(android.content.Intent arg0, int arg1) {
            return delegate.queryIntentActivities(arg0, arg1);
        }

        @Override
        public java.util.List<android.content.pm.ResolveInfo> queryIntentActivityOptions(android.content.ComponentName arg0, android.content.Intent[] arg1, android.content.Intent arg2, int arg3) {
            return delegate.queryIntentActivityOptions(arg0, arg1, arg2, arg3);
        }

        @Override
        public java.util.List<android.content.pm.ResolveInfo> queryBroadcastReceivers(android.content.Intent arg0, int arg1) {
            return delegate.queryBroadcastReceivers(arg0, arg1);
        }

        @Override
        public android.content.pm.ResolveInfo resolveService(android.content.Intent arg0, int arg1) {
            return delegate.resolveService(arg0, arg1);
        }

        @Override
        public java.util.List<android.content.pm.ResolveInfo> queryIntentServices(android.content.Intent arg0, int arg1) {
            return delegate.queryIntentServices(arg0, arg1);
        }

        @Override
        public java.util.List<android.content.pm.ResolveInfo> queryIntentContentProviders(android.content.Intent arg0, int arg1) {
            return delegate.queryIntentContentProviders(arg0, arg1);
        }

        @Override
        public android.content.pm.ProviderInfo resolveContentProvider(java.lang.String arg0, int arg1) {
            return delegate.resolveContentProvider(arg0, arg1);
        }

        @Override
        public java.util.List<android.content.pm.ProviderInfo> queryContentProviders(java.lang.String arg0, int arg1, int arg2) {
            return delegate.queryContentProviders(arg0, arg1, arg2);
        }

        @Override
        public android.content.pm.InstrumentationInfo getInstrumentationInfo(android.content.ComponentName arg0, int arg1) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getInstrumentationInfo(arg0, arg1);
        }

        @Override
        public java.util.List<android.content.pm.InstrumentationInfo> queryInstrumentation(java.lang.String arg0, int arg1) {
            return delegate.queryInstrumentation(arg0, arg1);
        }

        @Override
        public android.graphics.drawable.Drawable getDrawable(java.lang.String arg0, int arg1, android.content.pm.ApplicationInfo arg2) {
            return delegate.getDrawable(arg0, arg1, arg2);
        }

        @Override
        public android.graphics.drawable.Drawable getActivityIcon(android.content.ComponentName arg0) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getActivityIcon(arg0);
        }

        @Override
        public android.graphics.drawable.Drawable getActivityIcon(android.content.Intent arg0) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getActivityIcon(arg0);
        }

        @Override
        public android.graphics.drawable.Drawable getActivityBanner(android.content.ComponentName arg0) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getActivityBanner(arg0);
        }

        @Override
        public android.graphics.drawable.Drawable getActivityBanner(android.content.Intent arg0) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getActivityBanner(arg0);
        }

        @Override
        public android.graphics.drawable.Drawable getDefaultActivityIcon() {
            return delegate.getDefaultActivityIcon();
        }

        @Override
        public android.graphics.drawable.Drawable getApplicationIcon(android.content.pm.ApplicationInfo arg0) {
            return delegate.getApplicationIcon(arg0);
        }

        @Override
        public android.graphics.drawable.Drawable getApplicationIcon(java.lang.String arg0) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getApplicationIcon(arg0);
        }

        @Override
        public android.graphics.drawable.Drawable getApplicationBanner(android.content.pm.ApplicationInfo arg0) {
            return delegate.getApplicationBanner(arg0);
        }

        @Override
        public android.graphics.drawable.Drawable getApplicationBanner(java.lang.String arg0) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getApplicationBanner(arg0);
        }

        @Override
        public android.graphics.drawable.Drawable getActivityLogo(android.content.ComponentName arg0) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getActivityLogo(arg0);
        }

        @Override
        public android.graphics.drawable.Drawable getActivityLogo(android.content.Intent arg0) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getActivityLogo(arg0);
        }

        @Override
        public android.graphics.drawable.Drawable getApplicationLogo(android.content.pm.ApplicationInfo arg0) {
            return delegate.getApplicationLogo(arg0);
        }

        @Override
        public android.graphics.drawable.Drawable getApplicationLogo(java.lang.String arg0) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getApplicationLogo(arg0);
        }

        @Override
        public android.graphics.drawable.Drawable getUserBadgedIcon(android.graphics.drawable.Drawable arg0, android.os.UserHandle arg1) {
            return delegate.getUserBadgedIcon(arg0, arg1);
        }

        @Override
        public android.graphics.drawable.Drawable getUserBadgedDrawableForDensity(android.graphics.drawable.Drawable arg0, android.os.UserHandle arg1, android.graphics.Rect arg2, int arg3) {
            return delegate.getUserBadgedDrawableForDensity(arg0, arg1, arg2, arg3);
        }

        @Override
        public java.lang.CharSequence getUserBadgedLabel(java.lang.CharSequence arg0, android.os.UserHandle arg1) {
            return delegate.getUserBadgedLabel(arg0, arg1);
        }

        @Override
        public java.lang.CharSequence getText(java.lang.String arg0, int arg1, android.content.pm.ApplicationInfo arg2) {
            return delegate.getText(arg0, arg1, arg2);
        }

        @Override
        public android.content.res.XmlResourceParser getXml(java.lang.String arg0, int arg1, android.content.pm.ApplicationInfo arg2) {
            return delegate.getXml(arg0, arg1, arg2);
        }

        @Override
        public java.lang.CharSequence getApplicationLabel(android.content.pm.ApplicationInfo arg0) {
            return delegate.getApplicationLabel(arg0);
        }

        @Override
        public android.content.res.Resources getResourcesForActivity(android.content.ComponentName arg0) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getResourcesForActivity(arg0);
        }

        @Override
        public android.content.res.Resources getResourcesForApplication(android.content.pm.ApplicationInfo arg0) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getResourcesForApplication(arg0);
        }

        @Override
        public android.content.res.Resources getResourcesForApplication(java.lang.String arg0) throws android.content.pm.PackageManager.NameNotFoundException {
            return delegate.getResourcesForApplication(arg0);
        }

        @Override
        public void verifyPendingInstall(int arg0, int arg1) {
            delegate.verifyPendingInstall(arg0, arg1);
        }

        @Override
        public void extendVerificationTimeout(int arg0, int arg1, long arg2) {
            delegate.extendVerificationTimeout(arg0, arg1, arg2);
        }

        @Override
        public void setInstallerPackageName(java.lang.String arg0, java.lang.String arg1) {
            delegate.setInstallerPackageName(arg0, arg1);
        }

        @Override
        public java.lang.String getInstallerPackageName(java.lang.String arg0) {
            return delegate.getInstallerPackageName(arg0);
        }

        @Override
        public void addPackageToPreferred(java.lang.String arg0) {
            delegate.addPackageToPreferred(arg0);
        }

        @Override
        public void removePackageFromPreferred(java.lang.String arg0) {
            delegate.removePackageFromPreferred(arg0);
        }

        @Override
        public java.util.List<android.content.pm.PackageInfo> getPreferredPackages(int arg0) {
            return delegate.getPreferredPackages(arg0);
        }

        @Override
        public void addPreferredActivity(android.content.IntentFilter arg0, int arg1, android.content.ComponentName[] arg2, android.content.ComponentName arg3) {
            delegate.addPreferredActivity(arg0, arg1, arg2, arg3);
        }

        @Override
        public void clearPackagePreferredActivities(java.lang.String arg0) {
            delegate.clearPackagePreferredActivities(arg0);
        }

        @Override
        public int getPreferredActivities(java.util.List<android.content.IntentFilter> arg0, java.util.List<android.content.ComponentName> arg1, java.lang.String arg2) {
            return delegate.getPreferredActivities(arg0, arg1, arg2);
        }

        @Override
        public void setComponentEnabledSetting(android.content.ComponentName arg0, int arg1, int arg2) {
            delegate.setComponentEnabledSetting(arg0, arg1, arg2);
        }

        @Override
        public int getComponentEnabledSetting(android.content.ComponentName arg0) {
            return delegate.getComponentEnabledSetting(arg0);
        }

        @Override
        public void setApplicationEnabledSetting(java.lang.String arg0, int arg1, int arg2) {
            delegate.setApplicationEnabledSetting(arg0, arg1, arg2);
        }

        @Override
        public int getApplicationEnabledSetting(java.lang.String arg0) {
            return delegate.getApplicationEnabledSetting(arg0);
        }

        @Override
        public boolean isSafeMode() {
            return delegate.isSafeMode();
        }

        @Override
        public void setApplicationCategoryHint(java.lang.String arg0, int arg1) {
            delegate.setApplicationCategoryHint(arg0, arg1);
        }

        @Override
        public android.content.pm.PackageInstaller getPackageInstaller() {
            return delegate.getPackageInstaller();
        }

        @Override
        public boolean canRequestPackageInstalls() {
            return delegate.canRequestPackageInstalls();
        }

    }
}
