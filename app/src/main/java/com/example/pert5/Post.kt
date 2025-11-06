package com.example.pert5

import android.net.Uri

data class Post(
    var username: String,
    val profileImageRes: Int,
    val postImageRes: Int? = null,
    var postImageUri: Uri? = null,
    var caption: String
)
