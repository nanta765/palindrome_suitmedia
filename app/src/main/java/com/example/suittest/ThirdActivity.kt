package com.example.suittest

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.suittest.databinding.ActivityThirdBinding

class ThirdActivity : AppCompatActivity() {
    private val viewModel: UserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityThirdBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.toolbar.tvTitle.text = "Third Screen"
        b.toolbar.btnBack.setOnClickListener { finish() }

        val adapter = UserAdapter {
            setResult(RESULT_OK, Intent().putExtra("selected", it.fullName))
            finish()
        }
        val manager = LinearLayoutManager(this)
        b.rvUsers.layoutManager = manager
        b.rvUsers.adapter = adapter
        b.rvUsers.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                if (dy > 0 && manager.findLastVisibleItemPosition() >= adapter.itemCount - 3) viewModel.loadNext()
            }
        })
        b.swipe.setColorSchemeResources(R.color.primary)
        b.swipe.setOnRefreshListener { viewModel.refresh() }
        b.swipe.setOnChildScrollUpCallback { _, _ -> b.rvUsers.canScrollVertically(-1) }

        viewModel.state.observe(this) { state ->
            adapter.submitList(state.users) {
                // layar tinggi: isi belum bisa di-scroll, muat halaman berikutnya
                if (!state.loading && state.error == null && state.users.isNotEmpty()) {
                    b.rvUsers.post { if (!b.rvUsers.canScrollVertically(1)) viewModel.loadNext() }
                }
            }
            b.swipe.isRefreshing = state.loading
            b.tvEmpty.isVisible = state.users.isEmpty() && !state.loading
            b.tvEmpty.text = state.error?.let { "$it\n\nTarik ke bawah untuk coba lagi" } ?: "Belum ada user"
            if (state.error != null && state.users.isNotEmpty()) {
                Toast.makeText(this, state.error, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
