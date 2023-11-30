package dev.themobileapps.cp3.pos.dto

data class CustomerInfoDto(
    var proceed: Boolean = false,
    var name: String = "",
    var address: String = "",
    var tinNo: String = "",
    var businessStyle: String = ""
)