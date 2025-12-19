package com.example.myapplication1

import java.io.Serializable

data class ParentData(
    val name: String,
    val login: String,
    val password: String
) : Serializable
