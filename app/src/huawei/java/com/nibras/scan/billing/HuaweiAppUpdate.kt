package com.nibras.scan.billing

import android.app.Activity
import android.content.Intent
import android.util.Log
import com.huawei.hms.jos.AppParams
import com.huawei.hms.jos.JosApps
import com.huawei.updatesdk.service.appmgr.bean.ApkUpgradeInfo
import com.huawei.updatesdk.service.otaupdate.CheckUpdateCallBack
import com.huawei.updatesdk.service.otaupdate.UpdateKey
import java.lang.ref.WeakReference

/** AppGallery Kit update check (huawei flavor only). Never blocks start-up. */
object HuaweiAppUpdate {
    private const val TAG = "NibrasScan-Update"

    fun checkOnLaunch(activity: Activity) {
        try {
            try {
                JosApps.getJosAppsClient(activity).init(AppParams()).addOnFailureListener { Log.w(TAG, "JOS init failed: $it") }
            } catch (t: Throwable) { Log.w(TAG, "JOS init error: $t") }
            val ref = WeakReference(activity)
            JosApps.getAppUpdateClient(activity).checkAppUpdate(activity, object : CheckUpdateCallBack {
                override fun onUpdateInfo(intent: Intent?) {
                    if (intent == null) return
                    val a = ref.get() ?: return
                    val info = intent.getSerializableExtra(UpdateKey.INFO)
                    if (!a.isFinishing && info is ApkUpgradeInfo) {
                        JosApps.getAppUpdateClient(a).showUpdateDialog(a, info, false)
                    }
                    if (intent.getBooleanExtra(UpdateKey.MUST_UPDATE, false)) a.finishAffinity()
                }
                override fun onMarketInstallInfo(intent: Intent?) {}
                override fun onMarketStoreError(responseCode: Int) {}
                override fun onUpdateStoreError(responseCode: Int) {}
            })
        } catch (t: Throwable) { Log.w(TAG, "checkAppUpdate failed: $t") }
    }
}
