/*
 * SPDX-FileCopyrightText: 2026 JoestarLabs
 * SPDX-License-Identifier: BSD-2-Clause
 */
package com.draco.buoy.receivers

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.draco.buoy.repositories.profiles.ProfileManager
import com.draco.buoy.utils.PermissionUtils

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }

        if (!PermissionUtils.isPermissionsGranted(context, Manifest.permission.WRITE_SECURE_SETTINGS)) {
            Log.w(TAG, "Skipping profile reapply on $action: WRITE_SECURE_SETTINGS not granted")
            return
        }

        try {
            val reapplied = ProfileManager(context).reapply()
            Log.i(TAG, "Handled $action: reapplied=$reapplied")
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException reapplying profile on $action", e)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to reapply profile on $action", e)
        }
    }

    companion object {
        private const val TAG = "BootReceiver"
    }
}
