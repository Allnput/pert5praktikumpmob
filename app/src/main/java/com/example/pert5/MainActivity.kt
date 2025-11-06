package com.example.pert5

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pert5.databinding.ActivityMainBinding
import com.example.pert5.databinding.DialogAddPostBinding

class MainActivity : AppCompatActivity(), FeedAdapter.OnPostActionListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var storyAdapter: StoryAdapter
    private lateinit var feedAdapter: FeedAdapter

    private val stories = mutableListOf<Story>()
    private val posts = mutableListOf<Post>()

    private val defaultAvatars = listOf(
        R.drawable.skindora,
        R.drawable.skindokter,
        R.drawable.skinkepsek,
        R.drawable.skinbhayangkari,
        R.drawable.skinbapak,
        R.drawable.skinpilot
    )

    private val userProfileMap = mutableMapOf<String, Int>()

    private fun pickRandomAvatar(): Int = defaultAvatars.random()

    private var tempImageUri: Uri? = null
    private lateinit var dialogBinding: DialogAddPostBinding
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            tempImageUri = uri
            dialogBinding.ivPreview.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userProfileMap["Bu bayang"] = R.drawable.skinbhayangkari
        userProfileMap["Dora cyng"] = R.drawable.skindora
        userProfileMap["bpk budi"] = R.drawable.skinbapak
        userProfileMap["kepsek"] = R.drawable.skinkepsek
        userProfileMap["mas jono"] = R.drawable.skindokter
        userProfileMap["Piyot"] = R.drawable.skinpilot

        stories.addAll(
            listOf(
                Story("Bu bayang", userProfileMap["Bu bayang"]!!),
                Story("Dora cyng", userProfileMap["Dora cyng"]!!),
                Story("bpk budi", userProfileMap["bpk budi"]!!),
                Story("kepsek", userProfileMap["kepsek"]!!),
                Story("mas jono", userProfileMap["mas jono"]!!),
                Story("Piyot", userProfileMap["Piyot"]!!)
            )
        )

        posts.addAll(
            listOf(
                Post("Bu bayang", userProfileMap["Bu bayang"]!!, R.drawable.pem1, caption = "Inpokan permabaran pakcik!"),
                Post("Dora cyng", userProfileMap["Dora cyng"]!!, R.drawable.pem2, caption = "P balap"),
                Post("bpk budi", userProfileMap["bpk budi"]!!, R.drawable.pem3, caption = "info Mancing mania Mantap"),
                Post("kepsek", userProfileMap["kepsek"]!!, R.drawable.pem4, caption = "C3L4M4T P461 6UYS"),
                Post("mas jono", userProfileMap["mas jono"]!!, R.drawable.pem5, caption = "There no place for us here")
            )
        )

        storyAdapter = StoryAdapter(stories)
        feedAdapter = FeedAdapter(posts, this) // 🔹 kirim listener

        binding.rvStories.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvStories.adapter = storyAdapter

        binding.rvFeed.layoutManager = LinearLayoutManager(this)
        binding.rvFeed.adapter = feedAdapter

        binding.fabAdd.setOnClickListener { showAddPostDialog() }
    }

    private fun showAddPostDialog(editPosition: Int? = null) {
        dialogBinding = DialogAddPostBinding.inflate(layoutInflater)
        tempImageUri = null
        dialogBinding.ivPreview.setImageDrawable(null)

        val dialog = AlertDialog.Builder(this)
            .setTitle(if (editPosition == null) "Tambah Postingan" else "Edit Postingan")
            .setView(dialogBinding.root)
            .setPositiveButton(if (editPosition == null) "Tambah" else "Simpan") { d, _ ->
                val username = dialogBinding.etUsername.text.toString().trim()
                val caption = dialogBinding.etCaption.text.toString().trim()

                if (username.isNotEmpty() && caption.isNotEmpty()) {
                    val profileImage = userProfileMap.getOrPut(username) { pickRandomAvatar() }

                    if (editPosition == null) {
                        val newPost = Post(username, profileImage, R.drawable.ic_launcher_background, tempImageUri, caption)
                        posts.add(0, newPost)
                        feedAdapter.notifyItemInserted(0)
                        if (stories.none { it.name == username }) {
                            stories.add(Story(username, profileImage))
                            storyAdapter.notifyItemInserted(stories.size - 1)
                        }
                    } else {
                        val post = posts[editPosition]
                        post.username = username
                        post.caption = caption
                        post.postImageUri = tempImageUri
                        feedAdapter.notifyItemChanged(editPosition)
                    }
                }
                d.dismiss()
            }
            .setNegativeButton("Batal") { d, _ -> d.dismiss() }
            .create()

        editPosition?.let {
            val post = posts[it]
            dialogBinding.etUsername.setText(post.username)
            dialogBinding.etCaption.setText(post.caption)
            post.postImageUri?.let { uri -> dialogBinding.ivPreview.setImageURI(uri) }
        }

        dialog.show()
        dialogBinding.btnSelectImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }
    }

    override fun onEditPost(position: Int) {
        showAddPostDialog(position)
    }

    override fun onDeletePost(position: Int) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Postingan")
            .setMessage("Yakin ingin menghapus postingan ini?")
            .setPositiveButton("Hapus") { d, _ ->
                posts.removeAt(position)
                feedAdapter.notifyItemRemoved(position)
                d.dismiss()
            }
            .setNegativeButton("Batal") { d, _ -> d.dismiss() }
            .show()
    }
}
