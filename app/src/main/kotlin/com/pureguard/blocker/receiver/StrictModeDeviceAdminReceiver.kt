package com.pureguard.blocker.receiver

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import com.pureguard.blocker.data.local.datastore.DirectBootStore
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class StrictModeDeviceAdminReceiver : DeviceAdminReceiver() {
    @Inject lateinit var directBootStore: DirectBootStore
    override fun onDisableRequested(context: Context, intent: Intent): CharSequence =
        if (directBootStore.readSnapshot().isActive) "Strict Mode is active. Removing Device Admin is blocked until your lock timer ends."
        else "Disabling uninstall protection removes PureGuard's anti-bypass safeguard."
}
