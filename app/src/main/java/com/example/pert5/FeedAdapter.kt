package com.example.pert5

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.example.pert5.databinding.ItemPostBinding

class FeedAdapter(
    private val posts: MutableList<Post>,
    private val listener: OnPostActionListener
) : RecyclerView.Adapter<FeedAdapter.ViewHolder>() {

    interface OnPostActionListener {
        fun onEditPost(position: Int)
        fun onDeletePost(position: Int)
    }

    inner class ViewHolder(val binding: ItemPostBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val post = posts[position]

        holder.binding.tvUsernamePost.text = post.username
        holder.binding.imgProfilePost.setImageResource(post.profileImageRes)
        holder.binding.tvCaption.text = post.caption

        if (post.postImageUri != null) {
            holder.binding.imgPost.setImageURI(post.postImageUri)
        } else if (post.postImageRes != null) {
            holder.binding.imgPost.setImageResource(post.postImageRes)
        } else {
            holder.binding.imgPost.setImageResource(R.drawable.ic_launcher_background)
        }

        holder.binding.btnOptions.setOnClickListener {
            val popup = PopupMenu(holder.itemView.context, it)
            popup.menu.add("Edit")
            popup.menu.add("Delete")

            popup.setOnMenuItemClickListener { menuItem ->
                when (menuItem.title) {
                    "Edit" -> listener.onEditPost(position)
                    "Delete" -> listener.onDeletePost(position)
                }
                true
            }
            popup.show()
        }
    }

    override fun getItemCount() = posts.size
}
