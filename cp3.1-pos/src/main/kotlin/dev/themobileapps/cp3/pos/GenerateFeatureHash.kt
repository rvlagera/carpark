package dev.themobileapps.cp3.pos

import dev.themobileapps.cp3.pos.service.FeatureService

fun main(args: Array<String>) {
    val featureCode = "${args[0]}_(${args[1]})"
    println("Feature Code: $featureCode")
    // compute md5 hash
    val md5 = java.security.MessageDigest.getInstance("MD5")
    val hashBytes = md5.digest(featureCode.toByteArray())
    // get only 32 characters
    val hashString = hashBytes.joinToString("") { "%02x".format(it) }.take(32)

    print(hashString.lowercase())
}