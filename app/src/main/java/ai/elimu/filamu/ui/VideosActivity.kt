package ai.elimu.filamu.ui

import ai.elimu.analytics.utils.BundleKeys
import ai.elimu.analytics.utils.LearningEventUtil
import ai.elimu.common.utils.ui.setLightStatusBar
import ai.elimu.common.utils.ui.setStatusBarColorCompat
import ai.elimu.content_provider.utils.ContentProviderUtil
import ai.elimu.filamu.BuildConfig
import ai.elimu.filamu.R
import ai.elimu.filamu.data.video.viewmodel.LoadVideosUiState
import ai.elimu.filamu.data.video.viewmodel.VideoViewModel
import ai.elimu.filamu.data.video.viewmodel.VideoViewModelImpl
import ai.elimu.filamu.databinding.ActivityVideosBinding
import ai.elimu.filamu.databinding.ActivityVideosCoverViewBinding
import ai.elimu.filamu.ui.video.VideoActivity
import ai.elimu.filamu.util.SingleClickListener
import ai.elimu.filamu.util.readImageBytes
import ai.elimu.model.v2.enums.analytics.LearningEventType
import ai.elimu.model.v2.gson.content.VideoGson
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import timber.log.Timber

@AndroidEntryPoint
class VideosActivity : AppCompatActivity() {

    private lateinit var videoViewModel: VideoViewModel
    private lateinit var binding: ActivityVideosBinding

    var TAG: String = VideosActivity::class.java.name

    private lateinit var drawerToggle: ActionBarDrawerToggle
    private var selectedFilter: SkillFilter = SkillFilter.All

    /** All videos, or null until they have been loaded. */
    private var allVideos: List<VideoGson>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        Timber.tag(TAG).i("onCreate")
        super.onCreate(savedInstanceState)

        binding = ActivityVideosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // A selection made before the Activity was re-created takes priority over the launch Intent
        selectedFilter = savedInstanceState?.let { SkillFilter.entries[it.getInt(KEY_FILTER_INDEX)] }
            ?: SkillFilter.fromSkillNames(
                intent.getStringExtra(SkillFilter.EXTRA_LITERACY_SKILL),
                intent.getStringExtra(SkillFilter.EXTRA_NUMERACY_SKILL)
            )
        initNavigationDrawer()

        initViewModels()
        initData()

        window.apply {
            setLightStatusBar()
            setStatusBarColorCompat(R.color.colorPrimaryDark)
        }
    }

    override fun onStart() {
        Timber.tag(TAG).i("onStart")
        super.onStart()

        // Reset the state of the GridLayout
        binding.videosProgressBar.visibility = View.VISIBLE
        binding.gridLayoutVideos.visibility = View.GONE
        binding.gridLayoutVideos.removeAllViews()
        binding.noVideosTextView.visibility = View.GONE
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_FILTER_INDEX, SkillFilter.entries.indexOf(selectedFilter))
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return drawerToggle.onOptionsItemSelected(item) || super.onOptionsItemSelected(item)
    }

    private fun initNavigationDrawer() {
        drawerToggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            R.string.open_navigation_drawer,
            R.string.close_navigation_drawer
        )
        binding.drawerLayout.addDrawerListener(drawerToggle)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        drawerToggle.syncState()

        // Close the drawer, rather than the app, when the back button is pressed
        val backPressedCallback = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() {
                binding.drawerLayout.closeDrawer(GravityCompat.START)
            }
        }
        onBackPressedDispatcher.addCallback(this, backPressedCallback)
        binding.drawerLayout.addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            override fun onDrawerOpened(drawerView: View) {
                backPressedCallback.isEnabled = true
            }

            override fun onDrawerClosed(drawerView: View) {
                backPressedCallback.isEnabled = false
            }
        })

        // Each menu item's ID is the index of its filter
        val menu = binding.navigationView.menu
        // "All videos" is added first, so that it is listed above the two categories
        menu.add(Menu.NONE, 0, Menu.NONE, R.string.all_videos).isCheckable = true
        val literacyMenu = menu.addSubMenu(R.string.skill_category_literacy)
        val numeracyMenu = menu.addSubMenu(R.string.skill_category_numeracy)
        SkillFilter.entries.forEachIndexed { index, filter ->
            val subMenu = when (filter) {
                SkillFilter.All -> return@forEachIndexed
                is SkillFilter.Literacy -> literacyMenu
                is SkillFilter.Numeracy -> numeracyMenu
            }
            subMenu.add(Menu.NONE, index, Menu.NONE, filter.labelResId).isCheckable = true
        }

        binding.navigationView.setNavigationItemSelectedListener { item ->
            selectFilter(SkillFilter.entries[item.itemId])
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
        selectFilter(selectedFilter)
    }

    private fun selectFilter(filter: SkillFilter) {
        selectedFilter = filter
        binding.navigationView.setCheckedItem(SkillFilter.entries.indexOf(filter))
        supportActionBar?.setTitle(
            if (filter == SkillFilter.All) R.string.app_name else filter.labelResId
        )
        showVideos()
    }

    private fun initViewModels() {
        videoViewModel = ViewModelProvider(this)[VideoViewModelImpl::class.java]
    }

    private fun initData() {
        videoViewModel.getAllVideos()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                videoViewModel.uiState.collect { uiState ->
                    Timber.tag(TAG).d("uiState collected uiState: $uiState")
                    when (uiState) {
                        is LoadVideosUiState.Loading ->
                            binding.videosProgressBar.visibility = View.VISIBLE

                        is LoadVideosUiState.Success -> {
                            allVideos = uiState.videos
                            showVideos()
                        }
                    }
                }
            }
        }
    }

    private fun showVideos() {
        val videos = allVideos?.filter { selectedFilter.matches(it) } ?: return
        binding.gridLayoutVideos.removeAllViews()
        binding.videosProgressBar.visibility = View.GONE
        binding.noVideosTextView.visibility = if (videos.isEmpty()) View.VISIBLE else View.GONE

        // Create a View for each Video in the list
        for (video in videos) {
            Timber.tag(TAG).i("video.getId(): %s", video.id)
            Timber.tag(TAG).i("video.getTitle(): %s", video.title)

            val videoView = ActivityVideosCoverViewBinding.inflate(layoutInflater, binding.gridLayoutVideos, false)

            // Fetch the poster Image from the elimu.ai Content Provider (see https://github.com/elimu-ai/content-provider)
            val posterImage = video.posterImage
            if (posterImage == null) {
                Timber.tag(TAG).w("posterImage is null. Video id: %s", video.id)
            } else {
                lifecycleScope.launch(Dispatchers.IO) {
                    val posterImageGson = ContentProviderUtil.getImageGson(
                        posterImage.id,
                        applicationContext,
                        BuildConfig.CONTENT_PROVIDER_APPLICATION_ID
                    )
                    if (posterImageGson == null) {
                        Timber.tag(TAG).w("posterImageGson is null. Id: %s", posterImage.id)
                        return@launch
                    }
                    readImageBytes(posterImageGson.id)?.let { bytes ->
                        withContext(Dispatchers.Main) {
                            Glide.with(this@VideosActivity).load(bytes)
                                .into(videoView.coverImageView)
                        }
                    }
                }
            }

            val coverTitleTextView =
                videoView.coverTitleTextView
            coverTitleTextView.text = video.title


            videoView.root.setOnClickListener(object : SingleClickListener() {
                override fun onSingleClick(v: View?) {
                    Timber.tag(TAG).i("onClick")

                    Timber.tag(TAG).i("video.getId(): ${video.id}. Title: ${video.title}")

                    val intent = Intent(applicationContext, VideoActivity::class.java)
                    intent.putExtra(
                        BundleKeys.KEY_VIDEO_ID,
                        video.id
                    )
                    intent.putExtra(BundleKeys.KEY_VIDEO_TITLE, video.title)

//                    LearningEventUtil.reportVideoLearningEvent(
//                        videoGson = video,
//                        JSONObject().apply {
//                            put("eventType", LearningEventType.VIDEO_OPENED)
//                        },
//                        context = this@VideosActivity,
//                        analyticsApplicationId = BuildConfig.ANALYTICS_APPLICATION_ID)

                    startActivity(intent)
                }
            })

            binding.gridLayoutVideos.addView(videoView.root)
        }
        binding.gridLayoutVideos.visibility = View.VISIBLE
    }

    companion object {
        private const val KEY_FILTER_INDEX = "filter_index"
    }
}
