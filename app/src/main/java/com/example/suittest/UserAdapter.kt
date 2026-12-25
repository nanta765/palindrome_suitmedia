package com.example.suittest

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.CircleCropTransformation
import com.example.suittest.databinding.ItemUserBinding

class UserAdapter(private val onClick: (User) -> Unit) : ListAdapter<User, UserAdapter.Holder>(Diff) {
    class Holder(val b: ItemUserBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemUserBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val user = getItem(position)
        holder.b.tvFullName.text = user.fullName
        holder.b.tvEmail.text = user.email
        holder.b.ivAvatar.load(user.avatar) { transformations(CircleCropTransformation()) }
        holder.b.root.setOnClickListener { onClick(user) }
    }

    private object Diff : DiffUtil.ItemCallback<User>() {
        override fun areItemsTheSame(a: User, b: User) = a.id == b.id
        override fun areContentsTheSame(a: User, b: User) = a == b
    }
}
