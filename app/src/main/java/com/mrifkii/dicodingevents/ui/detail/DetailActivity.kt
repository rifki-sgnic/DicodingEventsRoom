package com.mrifkii.dicodingevents.ui.detail

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.text.HtmlCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.google.android.material.snackbar.Snackbar
import com.mrifkii.dicodingevents.R
import com.mrifkii.dicodingevents.data.Result
import com.mrifkii.dicodingevents.data.remote.response.Event
import com.mrifkii.dicodingevents.databinding.ActivityDetailBinding
import com.mrifkii.dicodingevents.ui.ViewModelFactory
import com.mrifkii.dicodingevents.utils.DateFormatter
import com.mrifkii.dicodingevents.data.local.entity.Event as EventEntity

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private val detailViewModel by viewModels<DetailViewModel> {
        ViewModelFactory.getInstance(application)
    }

    private var isFavorite: Boolean = false
    private var currentEvent: Event? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val eventId = intent.getIntExtra(EXTRA_ID, -1)

        detailViewModel.getEventId(eventId)

        detailViewModel.getDetailEvent.observe(this) { result ->
            if (result != null) {
                when (result) {
                    is Result.Loading -> showLoading(true)
                    is Result.Success -> {
                        showLoading(false)

                        currentEvent = result.data
                        setEventData(result.data)
                        binding.contentScroll.visibility = View.VISIBLE
                        binding.emptyStateDetail.visibility = View.GONE
                    }

                    is Result.Error -> {
                        showLoading(false)
                        result.error.getContentIfNotHandled()?.let { message ->
                            Snackbar.make(
                                binding.root,
                                message,
                                Snackbar.LENGTH_LONG
                            ).apply {
                                anchorView = binding.btnRegister
                                show()
                            }
                        }

                        if (currentEvent == null) {
                            binding.contentScroll.visibility = View.GONE
                            binding.emptyStateDetail.visibility = View.VISIBLE
                        }
                    }
                }
            }
        }

        detailViewModel.getFavoriteEventById.observe(this) { favoriteEvent ->
            isFavorite = favoriteEvent != null
            updateFavoriteIcon(isFavorite)
        }

        binding.fabFavorite.setOnClickListener {
            currentEvent?.let { event ->
                val eventEntity = EventEntity(
                    id = event.id,
                    name = event.name,
                    summary = event.summary,
                    mediaCover = event.mediaCover,
                    ownerName = event.ownerName,
                    cityName = event.cityName,
                    category = event.category,
                    beginTime = event.beginTime,
                    isFavorite = true
                )
                if (isFavorite) {
                    detailViewModel.deleteFavoriteEvent(eventEntity)
                    Snackbar.make(binding.root, "Removed from favorite", Snackbar.LENGTH_SHORT)
                        .apply {
                            anchorView = binding.btnRegister
                            show()
                        }
                } else {
                    detailViewModel.insertFavoriteEvent(eventEntity)
                    Snackbar.make(binding.root, "Added to favorite", Snackbar.LENGTH_SHORT).apply {
                        anchorView = binding.btnRegister
                        show()
                    }
                }
            }
        }
    }

    private fun updateFavoriteIcon(isFavorite: Boolean) {
        if (isFavorite) {
            binding.fabFavorite.setImageDrawable(
                ContextCompat.getDrawable(
                    this,
                    R.drawable.baseline_favorite_24
                )
            )
        } else {
            binding.fabFavorite.setImageDrawable(
                ContextCompat.getDrawable(
                    this,
                    R.drawable.baseline_favorite_border_24
                )
            )
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun setEventData(event: Event) {
        val remainingQuota = event.quota - event.registrants

        supportActionBar?.title = event.name
        binding.tvDetailName.text = event.name
        binding.tvDetailOwner.text = event.ownerName
        binding.tvDetailTime.text = DateFormatter.formatEventDate(event.beginTime)
        binding.tvDetailQuota.text = resources.getQuantityString(
            R.plurals.slots_remaining,
            remainingQuota,
            remainingQuota,
        )
        binding.tvDetailDescription.text = HtmlCompat.fromHtml(
            event.description,
            HtmlCompat.FROM_HTML_MODE_LEGACY
        )

        Glide.with(this)
            .load(event.mediaCover)
            .into(binding.ivDetailImage)

        binding.btnRegister.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = event.link.toUri()
            startActivity(intent)
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        if (isLoading) {
            binding.contentScroll.visibility = View.GONE
            binding.emptyStateDetail.visibility = View.GONE
        }
    }

    companion object {
        const val EXTRA_ID = "extra_id"
    }
}
