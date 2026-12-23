package com.volttracker.obdpoc.hub

import android.content.pm.PackageManager
import android.os.Build

/**
 * The Hub, the home screen app that may read [HubStatusProvider]. It is recognised by its signing
 * certificate and not by a signature permission, because it is signed with another key than this app.
 */
internal object HubApp {
    private val PACKAGES = setOf("com.jtn.hub", "com.jtn.hub.debug")

    /** SHA-256 of the Hub's signing certificate (`apksigner verify --print-certs`). */
    private const val CERTIFICATE = "9a3ba1fbd81f962ff3fa5eed02b641f724e8efb9e4b3089aa6cc0077628ebdb5"

    /** Always false below Android 9, which cannot check a certificate like this. */
    fun isHub(
        packages: PackageManager,
        caller: String?,
    ): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
            isHub(caller) { name, certificate ->
                packages.hasSigningCertificate(name, certificate, PackageManager.CERT_INPUT_SHA256)
            }

    /** [signedWith] says whether the named package is signed with the certificate of that SHA-256. */
    internal fun isHub(
        caller: String?,
        signedWith: (String, ByteArray) -> Boolean,
    ): Boolean = caller != null && caller in PACKAGES && signedWith(caller, CERTIFICATE.hexToByteArray())
}
