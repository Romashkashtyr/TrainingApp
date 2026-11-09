package com.example.main.ui.activity

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.core.base.BaseActivity
import com.example.core.data.datastore.StepsDataStore
import com.example.core.navigation.RouterHolder
import com.example.core.navigation.Screen
import com.example.core.utils.getLocalDate
import com.example.main.OnWorkoutClick
import com.example.main.ui.OnStepsClick
import com.example.main.R
import com.example.main.data.entitieModules.Water
import com.example.main.databinding.ActivityMainBinding
import com.example.main.databinding.NavHeaderMainBinding
import com.example.main.di.MainComponent
import com.example.main.di.modules.MainPresenterFactory
import com.example.main.service.StepsCounterService
import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.widget.Toast
import com.example.main.structures.DashboardItem
import com.example.main.ui.OnAddWaterClicked
import com.example.main.ui.OnFavoritesTrainingClick
import com.example.main.ui.OnTrainingClick
import com.example.main.ui.OnViewTrainingsClicked
import com.example.main.ui.adapters.DashboardAdapterDelegates
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.core.view.GravityCompat
import com.bumptech.glide.Glide
import com.example.main.ui.settings.SettingsFragment
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import moxy.ktx.moxyPresenter
import javax.inject.Inject

class MainActivity : BaseActivity(), MainView, OnAddWaterClicked,
    OnTrainingClick, OnFavoritesTrainingClick, OnViewTrainingsClicked, OnStepsClick, OnWorkoutClick,
    NavigationView.OnNavigationItemSelectedListener {

    private lateinit var sensorManager: SensorManager
    private var stepSensor: Sensor? = null

    @Inject
    lateinit var stepsDataStore: StepsDataStore

    @Inject
    lateinit var mainPresenterFactory: MainPresenterFactory

    private val mainPresenter by moxyPresenter {
        mainPresenterFactory.createMainPresenter()
    }
    private lateinit var binding: ActivityMainBinding

    private val errorReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == StepsCounterService.ACTION_ERROR) {
                val message = intent.getStringExtra(StepsCounterService.EXTRA_ERROR_MESSAGE)
                Toast.makeText(this@MainActivity, "Ошибка сервиса шагов: $message", Toast.LENGTH_LONG).show()
            }
        }
    }


    private val items = mutableListOf(
        DashboardItem.StepsItem(0),
        DashboardItem.WaterItem(0),
        DashboardItem.WorkoutItem(3),
        DashboardItem.TrainingListItem(),
        DashboardItem.FavoritesItem
    )


    private val adapterDelegate = DashboardAdapterDelegates(
        onAddWaterClicked = this,
        onTrainingClick = this,
        items = items,
        onFavoritesTrainingClick = this,
        onStepsClick = this,
        onWorkoutClick = this
    )


    init {
        MainComponent.getMainInstance().inject(this)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initRecycler()
        refreshFragment()
        mainPresenter.requestGetScreenData()
        mainPresenter.observeWater()
        mainPresenter.observeSteps(getLocalDate())

        startStepCounterService()
        setupNavigationDrawer()

        initSensor()
        checkRuntimePermission()
        restoringSteps()

        val filter = IntentFilter(StepsCounterService.ACTION_ERROR)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(errorReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(errorReceiver, filter)
        }
    }

    override fun onDestroy() {
        unregisterReceiver(errorReceiver)
        super.onDestroy()
    }


    override fun onAddWaterClicked(newAmount: Int) {
        mainPresenter. requestAddWater(newAmount)
    }

    override fun onWaterItemClick() {
        Log.d("WATER_NAV", "onWaterItemClick")
        binding.dashboardRecyclerView.visibility = View.GONE
        binding.mainFragmentContainer.visibility = View.VISIBLE

        RouterHolder.router.navigateToFragment(Screen.WaterFrag(
            this,
            R.id.mainFragmentContainer
        ),
            supportFragmentManager
        )
    }

    override fun onTrainingClick() {
        RouterHolder.router.navigateTo(Screen.TrainingNav(this))
    }


    override fun onViewTrainingsClicked() {
        Log.d("MainActivity", "onViewTrainingsClicked")
        // Implementation for viewing all trainings
    }

    override fun onFavoriteTrainingClick() {
        binding.dashboardRecyclerView.visibility = View.GONE
        binding.mainFragmentContainer.visibility = View.VISIBLE

        RouterHolder.router.navigateToFragment(
            Screen.TrainingFav(this,
                R.id.mainFragmentContainer
        ),
            supportFragmentManager
        )
    }



    override fun initListData(waterAmount: Int) {
//        binding.dashboardRecyclerView.apply {
//            layoutManager = LinearLayoutManager(this@MainActivity)
//            adapter = adapterDelegate
//        }
        adapterDelegate.updateWater(waterAmount)
    }

    private fun initRecycler() {
        binding.dashboardRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = adapterDelegate
        }
    }

    override fun addWater(waterCount: Int) {
        mainPresenter.requestAddWater(waterCount)
    }

    override fun updateSteps(steps: Int) {
        val updatedItems = items.toMutableList()

        val index = updatedItems.indexOfFirst {
            it is DashboardItem.StepsItem
        }

        if (index != -1) {
            updatedItems[index] = DashboardItem.StepsItem(steps)
            adapterDelegate.updateItems(updatedItems)
        }
    }

    override fun updateWater(amount: Int) {
        adapterDelegate.updateWater(amount)
    }

    override fun showWaterHistory(history: List<Water>) {
        // Not used in MainActivity, but required by interface
    }

    override fun onStepsClick() {
        binding.dashboardRecyclerView.visibility = View.GONE
        binding.mainFragmentContainer.visibility = View.VISIBLE

        RouterHolder.router.navigateToFragment(
            Screen.StepsFragmentRoute(this,
                R.id.mainFragmentContainer
            ),
            supportFragmentManager
        )
    }

    override fun onWorkoutClick() {
        binding.dashboardRecyclerView.visibility = View.GONE
        binding.mainFragmentContainer.visibility = View.VISIBLE

        RouterHolder.router.navigateToFragment(
            Screen.WorkoutFragment(
                this,
                R.id.mainFragmentContainer
            ),
            supportFragmentManager
        )
    }

    private fun onPlaylistsClick() {
        binding.dashboardRecyclerView.visibility = View.GONE
        binding.mainFragmentContainer.visibility = View.VISIBLE

        supportFragmentManager.beginTransaction()
            .replace(R.id.mainFragmentContainer, com.example.main.ui.playlist.PlaylistFragment.newInstance())
            .addToBackStack(null)
            .commit()
    }


    private fun checkRuntimePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACTIVITY_RECOGNITION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.ACTIVITY_RECOGNITION),
                    100
                )
            }
        }
    }

    private fun restoringSteps() {
        lifecycleScope.launch {
            val savedSteps = withContext(Dispatchers.IO) {
                stepsDataStore.getCurrentSteps()
            }

            withContext(Dispatchers.Main) {
                adapterDelegate.updateSteps(savedSteps)
            }
        }
    }

    private fun startStepCounterService() {

        val intent = StepsCounterService.getIntentService(this)

        ContextCompat.startForegroundService(
            this,
            intent
        )
    }

    private fun setupNavigationDrawer() {
        setSupportActionBar(binding.toolbar)

        val toggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            binding.toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        binding.navView.setNavigationItemSelectedListener(this)
        updateNavHeader()
    }

    private fun updateNavHeader() {
        val headerView = binding.navView.getHeaderView(0)
        val headerBinding = NavHeaderMainBinding.bind(headerView)

        val currentUser = FirebaseAuth.getInstance().currentUser
        currentUser?.let {
            headerBinding.userEmail.text = it.email
            headerBinding.userName.text = it.displayName ?: "Спортсмен"
            it.photoUrl?.let { uri ->
                Glide.with(this)
                    .load(uri)
                    .circleCrop()
                    .into(headerBinding.userAvatar)
            }
        }
    }

    override fun onNavigationItemSelected(item: android.view.MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_dashboard -> {
                supportFragmentManager.popBackStack(null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE)
            }
            R.id.nav_trainings -> onTrainingClick()
            R.id.nav_favorites -> onFavoriteTrainingClick()
            R.id.nav_steps -> onStepsClick()
            R.id.nav_water -> onWaterItemClick()
            R.id.nav_history -> onWorkoutClick()
            R.id.nav_playlists -> onPlaylistsClick()
            R.id.nav_settings -> openSettings()
            R.id.nav_logout -> showLogoutDialog()
        }
        binding.drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    private fun showLogoutDialog() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Выход")
            .setMessage("Вы уверены, что хотите выйти из аккаунта?")
            .setPositiveButton("Выйти") { _, _ -> logout() }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun logout() {
        FirebaseAuth.getInstance().signOut()
        showToast("Выход выполнен")
    }

    private fun openSettings() {
        binding.dashboardRecyclerView.visibility = View.GONE
        binding.mainFragmentContainer.visibility = View.VISIBLE

        supportFragmentManager.beginTransaction()
            .replace(R.id.mainFragmentContainer, SettingsFragment.newInstance())
            .addToBackStack(null)
            .commit()
    }

    override fun onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }

    private fun refreshFragment() {
        supportFragmentManager.addOnBackStackChangedListener {
            val hasFragment = supportFragmentManager.backStackEntryCount > 0

            binding.mainFragmentContainer.visibility = if (hasFragment) View.VISIBLE else View.GONE

            binding.dashboardRecyclerView.visibility = if (hasFragment) View.GONE else View.VISIBLE
        }
    }


    private fun initSensor() {
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager

        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    }


    companion object {
        fun getIntent(fromContext: Context) = Intent(fromContext, MainActivity::class.java)
    }


}