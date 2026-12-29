package com.example

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.StudyRepository
import com.example.data.TeacherCampCategory
import com.example.data.TeacherProfile
import com.example.firebase.configureAppCheck
import com.example.firebase.signOutUser
import com.example.notifications.StudyReminderManager
import com.example.ui.StreamState
import com.example.ui.StudyViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.components.MainTab
import com.example.ui.components.YilmazBottomNavBar
import com.example.ui.components.YilmazNavRail
import com.example.ui.components.YilmazTopBar
import com.example.ui.screens.AddTrialExamDialog
import com.example.ui.screens.AnalizScreen
import com.example.ui.screens.AppSettingsDialog
import com.example.ui.screens.CampVideoListScreen
import com.example.ui.screens.DerslerScreen
import com.example.ui.screens.SubjectPastQuestionsRoute
import com.example.ui.screens.HaftalikScreen
import com.example.ui.screens.OsymScreen
import com.example.ui.screens.ProgramScreen
import com.example.ui.screens.SmartNotebookDialog
import com.example.ui.screens.StopwatchDialog
import com.example.ui.screens.StudyReminderDialog
import com.example.ui.screens.TeacherCampCategoriesScreen
import com.example.ui.theme.ThemePreferenceManager
import com.example.ui.theme.YilmazTytTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent BEFORE UI, ViewModels, or Firebase operations.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            var isDarkTheme by remember { mutableStateOf(ThemePreferenceManager.isDarkTheme(this)) }

            SideEffect {
                val controller = WindowInsetsControllerCompat(window, window.decorView)
                controller.isAppearanceLightStatusBars = !isDarkTheme
                controller.isAppearanceLightNavigationBars = !isDarkTheme
            }

            YilmazTytTheme(darkTheme = isDarkTheme) {
                YilmazTytRoot(
                    isDarkTheme = isDarkTheme,
                    onSelectDarkTheme = { dark ->
                        isDarkTheme = dark
                        ThemePreferenceManager.setDarkTheme(this, dark)
                    }
                )
            }
        }
        enableImmersiveFullscreen()
    }

    override fun onResume() {
        super.onResume()
        enableImmersiveFullscreen()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            enableImmersiveFullscreen()
        }
    }

    private fun enableImmersiveFullscreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}

@Composable
private fun YilmazTytRoot(
    isDarkTheme: Boolean,
    onSelectDarkTheme: (Boolean) -> Unit
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (currentUser == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = currentUser!!.uid
        val userContact = currentUser?.email?.takeIf { it.isNotBlank() }
            ?: currentUser?.phoneNumber.orEmpty()
        val userDisplayName = currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "TYT Öğrencisi"
        val userPhotoUrl = currentUser?.photoUrl?.toString()?.takeIf { it.isNotBlank() }

        key(uid) {
            AuthenticatedYilmazApp(
                uid = uid,
                userDisplayName = userDisplayName,
                userContact = userContact,
                userPhotoUrl = userPhotoUrl,
                isDarkTheme = isDarkTheme,
                onSelectDarkTheme = onSelectDarkTheme
            )
        }
    }
}

@Composable
private fun AuthenticatedYilmazApp(
    uid: String,
    userDisplayName: String,
    userContact: String,
    userPhotoUrl: String?,
    isDarkTheme: Boolean,
    onSelectDarkTheme: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val repository = remember(uid) { StudyRepository(context) }
    val studyVm: StudyViewModel = viewModel(
        key = uid,
        factory = StudyViewModel.provideFactory(repository)
    )

    val dailyProgressState by studyVm.dailyProgressState.collectAsStateWithLifecycle()
    val studySessionsState by studyVm.studySessionsState.collectAsStateWithLifecycle()
    val trialExamsState by studyVm.trialExamsState.collectAsStateWithLifecycle()
    val smartNotesState by studyVm.smartNotesState.collectAsStateWithLifecycle()
    val topicProgressState by studyVm.topicProgressState.collectAsStateWithLifecycle()
    val selectedDateKey by studyVm.selectedDateKey.collectAsStateWithLifecycle()
    val weekOffset by studyVm.weekOffset.collectAsStateWithLifecycle()
    val stopwatchState by studyVm.stopwatch.collectAsStateWithLifecycle()
    val snackbarMsg by studyVm.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)

    var selectedTab by remember { mutableStateOf(MainTab.DERSLER) }
    var selectedSubjectFilter by remember { mutableStateOf("mat") }
    var activeTeacher by remember { mutableStateOf<TeacherProfile?>(null) }
    var activeCampCategory by remember { mutableStateOf<TeacherCampCategory?>(null) }

    var showStopwatchDialog by remember { mutableStateOf(false) }
    var showNotebookDialog by remember { mutableStateOf(false) }
    var showAddExamDialog by remember { mutableStateOf(false) }
    var addExamInitialType by remember { mutableStateOf("Genel") }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showRemindersDialog by remember { mutableStateOf(false) }
    var remindersEnabled by remember { mutableStateOf(StudyReminderManager.isEnabled(context)) }

    // Auto-hide 3-line top menu icon on scroll down, reappear on scroll up or navigation change
    var isTopMenuVisible by remember { mutableStateOf(true) }
    // Transparent bottom icons appear ONLY at the very bottom of the scroll container (zero overlap over cards)
    var isBottomBarVisible by remember { mutableStateOf(false) }
    LaunchedEffect(selectedTab, activeTeacher?.id, activeCampCategory?.id) {
        isTopMenuVisible = true
    }
    val topBarScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -6f) {
                    isTopMenuVisible = false
                } else if (available.y > 6f) {
                    isTopMenuVisible = true
                }
                return Offset.Zero
            }
        }
    }

    LaunchedEffect(snackbarMsg) {
        if (!snackbarMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(snackbarMsg!!)
            studyVm.clearSnackbar()
        }
    }

    val firstStreamError = listOf(
        dailyProgressState, studySessionsState, trialExamsState, smartNotesState, topicProgressState
    ).filterIsInstance<StreamState.Error>().firstOrNull()?.message

    LaunchedEffect(firstStreamError) {
        if (!firstStreamError.isNullOrBlank()) {
            snackbarHostState.showSnackbar(firstStreamError)
        }
    }

    val dailyProgressList = (dailyProgressState as? StreamState.Success)?.data.orEmpty()
    val studySessions = (studySessionsState as? StreamState.Success)?.data.orEmpty()
    val trialExams = (trialExamsState as? StreamState.Success)?.data.orEmpty()
    val smartNotes = (smartNotesState as? StreamState.Success)?.data.orEmpty()

    val completedSelectedDateSet = dailyProgressList
        .firstOrNull { it.dateKey == selectedDateKey || it.id == selectedDateKey }
        ?.completedTaskIds
        ?.toSet() ?: emptySet()

    if (selectedTab != MainTab.DERSLER && activeTeacher == null) {
        BackHandler {
            selectedTab = MainTab.DERSLER
        }
    }

    var appEntered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appEntered = true }
    val launchAlpha by animateFloatAsState(
        targetValue = if (appEntered) 1f else 0f,
        animationSpec = tween(360, easing = FastOutSlowInEasing),
        label = "app_launch_alpha"
    )
    val launchScale by animateFloatAsState(
        targetValue = if (appEntered) 1f else 0.985f,
        animationSpec = tween(380, easing = FastOutSlowInEasing),
        label = "app_launch_scale"
    )

    val cleanDrawerItemColors = NavigationDrawerItemDefaults.colors(
        selectedContainerColor = Color.Transparent,
        unselectedContainerColor = Color.Transparent,
        selectedIconColor = MaterialTheme.colorScheme.onBackground,
        selectedTextColor = MaterialTheme.colorScheme.onBackground,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurface
    )

    val isOsymDarkCanvas = selectedTab == MainTab.OSYM

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.background,
                drawerContentColor = MaterialTheme.colorScheme.onBackground,
                drawerShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp),
                modifier = Modifier.width(234.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.5.dp, Color(0xFF3B82F6).copy(alpha = 0.7f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (userPhotoUrl != null) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(userPhotoUrl)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "E-posta profil fotoğrafı",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = (userContact.firstOrNull() ?: userDisplayName.firstOrNull() ?: 'Y')
                                        .uppercaseChar()
                                        .toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userDisplayName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (userContact.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = userContact,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(8.dp))

                    // All app tabs with icons & names inside the 3-line menu
                    MainTab.entries.forEach { tab ->
                        val isSelected = selectedTab == tab
                        NavigationDrawerItem(
                            label = {
                                Text(
                                    text = tab.label,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                                )
                            },
                            selected = isSelected,
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = null
                                )
                            },
                            colors = cleanDrawerItemColors,
                            onClick = {
                                scope.launch { drawerState.close() }
                                if (tab != MainTab.DERSLER) {
                                    activeTeacher = null
                                    activeCampCategory = null
                                }
                                selectedTab = tab
                            },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    NavigationDrawerItem(
                        label = { Text("Kronometre") },
                        selected = false,
                        icon = { Icon(Icons.Rounded.Timer, contentDescription = null) },
                        colors = cleanDrawerItemColors,
                        onClick = {
                            scope.launch { drawerState.close() }
                            showStopwatchDialog = true
                        },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    NavigationDrawerItem(
                        label = {
                            Text(
                                text = "Ayarlar",
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        selected = false,
                        icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                        colors = cleanDrawerItemColors,
                        onClick = {
                            scope.launch { drawerState.close() }
                            showSettingsDialog = true
                        },
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .testTag("drawer_settings_item")
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    NavigationDrawerItem(
                        label = { Text("Çıkış Yap") },
                        selected = false,
                        icon = { Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null) },
                        colors = cleanDrawerItemColors,
                        onClick = {
                            scope.launch { drawerState.close() }
                            signOutUser(credentialManager, scope)
                        },
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isOsymDarkCanvas) Color(0xFF000000) else MaterialTheme.colorScheme.background
                )
                .graphicsLayer {
                    alpha = launchAlpha
                    scaleX = launchScale
                    scaleY = launchScale
                }
        ) {
            val isWideScreen = maxWidth >= 600.dp

            Scaffold(
                containerColor = if (isOsymDarkCanvas) Color(0xFF000000) else MaterialTheme.colorScheme.background,
                topBar = {
                    AnimatedVisibility(
                        visible = isTopMenuVisible,
                        enter = expandVertically(tween(200, easing = FastOutSlowInEasing)) + fadeIn(tween(180)),
                        exit = shrinkVertically(tween(200, easing = FastOutSlowInEasing)) + fadeOut(tween(140))
                    ) {
                        YilmazTopBar(
                            onOpenMenu = { scope.launch { drawerState.open() } },
                            iconTint = if (isOsymDarkCanvas) Color.White else MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = if (isWideScreen) 0.dp else 64.dp)
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = innerPadding.calculateTopPadding())
                        .nestedScroll(topBarScrollConnection)
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (isWideScreen) {
                            YilmazNavRail(
                                selectedTab = selectedTab,
                                onSelectTab = { newTab ->
                                    if (newTab != MainTab.DERSLER) {
                                        activeTeacher = null
                                        activeCampCategory = null
                                    }
                                    selectedTab = newTab
                                }
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .widthIn(max = 760.dp)
                                    .fillMaxSize()
                            ) {
                                AnimatedContent(
                                    targetState = selectedTab,
                                    transitionSpec = {
                                        (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                                            scaleIn(
                                                initialScale = 0.985f,
                                                animationSpec = tween(260, easing = FastOutSlowInEasing)
                                            )).togetherWith(
                                            fadeOut(tween(150, easing = FastOutSlowInEasing))
                                        )
                                    },
                                    label = "main_tab_transition"
                                ) { currentTab ->
                                    when (currentTab) {
                                        MainTab.DERSLER -> {
                                            val drillDepth = when {
                                                activeTeacher != null && activeCampCategory != null -> 2
                                                activeTeacher != null -> 1
                                                else -> 0
                                            }
                                            AnimatedContent(
                                                targetState = Triple(drillDepth, activeTeacher, activeCampCategory),
                                                transitionSpec = {
                                                    val goingForward = targetState.first >= initialState.first
                                                    if (goingForward) {
                                                        (slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { it / 4 } +
                                                            fadeIn(tween(240)))
                                                            .togetherWith(
                                                                slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { -it / 6 } +
                                                                    fadeOut(tween(160))
                                                            )
                                                    } else {
                                                        (slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { -it / 4 } +
                                                            fadeIn(tween(240)))
                                                            .togetherWith(
                                                                slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { it / 6 } +
                                                                    fadeOut(tween(160))
                                                            )
                                                    }
                                                },
                                                label = "dersler_drilldown_transition"
                                            ) { (_, teacher, campCategory) ->
                                                when {
                                                    teacher != null &&
                                                        campCategory != null &&
                                                        campCategory.id == "cikmis_sorular" -> SubjectPastQuestionsRoute(
                                                        subjectId = teacher.subjectId,
                                                        onBack = { activeCampCategory = null },
                                                        onAtBottomChanged = {
                                                            if (currentTab == selectedTab) isBottomBarVisible = it
                                                        }
                                                    )

                                                    teacher != null && campCategory != null -> CampVideoListScreen(
                                                        teacher = teacher,
                                                        category = campCategory,
                                                        onBack = { activeCampCategory = null },
                                                        onAtBottomChanged = {
                                                            if (currentTab == selectedTab) isBottomBarVisible = it
                                                        }
                                                    )

                                                    teacher != null -> TeacherCampCategoriesScreen(
                                                        teacher = teacher,
                                                        onSelectCategory = { cat -> activeCampCategory = cat },
                                                        onBack = { activeTeacher = null },
                                                        onAtBottomChanged = {
                                                            if (currentTab == selectedTab) isBottomBarVisible = it
                                                        }
                                                    )

                                                    else -> DerslerScreen(
                                                        selectedSubjectId = selectedSubjectFilter,
                                                        onSelectSubjectId = { selectedSubjectFilter = it },
                                                        onSelectTeacher = { picked ->
                                                            activeTeacher = picked
                                                            activeCampCategory = null
                                                        },
                                                        onAtBottomChanged = {
                                                            if (currentTab == selectedTab) isBottomBarVisible = it
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        MainTab.PROGRAM -> ProgramScreen(
                                            selectedDateKey = selectedDateKey,
                                            completedTaskIds = completedSelectedDateSet,
                                            onShiftDate = { studyVm.shiftSelectedDate(it) },
                                            onSelectDateKey = { studyVm.selectDateKey(it) },
                                            onToggleTask = { taskId ->
                                                studyVm.toggleDailyTask(selectedDateKey, taskId)
                                            },
                                            onAtBottomChanged = {
                                                if (currentTab == selectedTab) isBottomBarVisible = it
                                            }
                                        )

                                        MainTab.ANALIZ -> AnalizScreen(
                                            stopwatchState = stopwatchState,
                                            smartNotesCount = smartNotes.size,
                                            trialExams = trialExams,
                                            onOpenStopwatch = { showStopwatchDialog = true },
                                            onOpenSmartNotebook = { showNotebookDialog = true },
                                            onOpenAddExam = { examType ->
                                                addExamInitialType = examType
                                                showAddExamDialog = true
                                            },
                                            onUpdateExamWeakTopics = { examId, weakTopics ->
                                                studyVm.updateTrialExamWeakTopics(examId, weakTopics)
                                            },
                                            onDeleteExam = { studyVm.deleteTrialExam(it) },
                                            onAtBottomChanged = {
                                                if (currentTab == selectedTab) isBottomBarVisible = true
                                            }
                                        )

                                        MainTab.OSYM -> OsymScreen(
                                            onStartExamTimer = {
                                                studyVm.startTytExamTimer()
                                                showStopwatchDialog = true
                                            },
                                            onAtBottomChanged = {
                                                if (currentTab == selectedTab) isBottomBarVisible = it
                                            }
                                        )

                                        MainTab.HAFTALIK -> HaftalikScreen(
                                            weekOffset = weekOffset,
                                            dailyProgressList = dailyProgressList,
                                            studySessions = studySessions,
                                            trialExams = trialExams,
                                            onShiftWeek = { studyVm.shiftWeek(it) },
                                            onAtBottomChanged = {
                                                if (currentTab == selectedTab) isBottomBarVisible = true
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Transparent bottom icons: always visible on short Analiz/Haftalık screens,
                    // and shown cleanly at scroll bottom on scrollable screens (zero card overlap).
                    val showFloatingBottomBar = isBottomBarVisible ||
                        selectedTab == MainTab.ANALIZ ||
                        selectedTab == MainTab.HAFTALIK

                    if (!isWideScreen) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showFloatingBottomBar,
                            enter = fadeIn(tween(220)) + slideInVertically(tween(240)) { it / 2 },
                            exit = fadeOut(tween(150)) + slideOutVertically(tween(180)) { it / 2 },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        ) {
                            YilmazBottomNavBar(
                                selectedTab = selectedTab,
                                onSelectTab = { newTab ->
                                    if (newTab != MainTab.DERSLER) {
                                        activeTeacher = null
                                        activeCampCategory = null
                                    }
                                    selectedTab = newTab
                                },
                                forceLightIcons = isOsymDarkCanvas
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSettingsDialog) {
        AppSettingsDialog(
            isDarkTheme = isDarkTheme,
            remindersEnabled = remindersEnabled,
            onSelectDarkTheme = onSelectDarkTheme,
            onOpenNotifications = {
                showSettingsDialog = false
                showRemindersDialog = true
            },
            onDismiss = { showSettingsDialog = false }
        )
    }

    if (showStopwatchDialog) {
        StopwatchDialog(
            state = stopwatchState,
            onDismiss = { showStopwatchDialog = false },
            onSelectSubject = { studyVm.setStopwatchSubject(it) },
            onSelectMode = { studyVm.setStopwatchMode(it) },
            onToggleRunning = { studyVm.toggleStopwatch() },
            onRecordLap = { studyVm.recordStopwatchLap() },
            onReset = { studyVm.resetStopwatch() },
            onSaveSession = { note -> studyVm.saveStopwatchSession(note) },
            onQuickAddMinutes = { subject, mins -> studyVm.logQuickMinutes(subject, mins) }
        )
    }

    if (showNotebookDialog) {
        SmartNotebookDialog(
            notes = smartNotes,
            onDismiss = { showNotebookDialog = false },
            onAddNote = { title, subject, content -> studyVm.addSmartNote(title, subject, content) },
            onTogglePin = { studyVm.toggleSmartNotePin(it) },
            onDeleteNote = { studyVm.deleteSmartNote(it) }
        )
    }

    if (showAddExamDialog) {
        AddTrialExamDialog(
            initialExamType = addExamInitialType,
            onDismiss = { showAddExamDialog = false },
            onSave = { title, examType, weakTopics, trD, trY, matD, matY, sosD, sosY, fenD, fenY ->
                studyVm.addTrialExam(
                    title = title,
                    examType = examType,
                    weakTopics = weakTopics,
                    turkceCorrect = trD,
                    turkceWrong = trY,
                    matCorrect = matD,
                    matWrong = matY,
                    sosyalCorrect = sosD,
                    sosyalWrong = sosY,
                    fenCorrect = fenD,
                    fenWrong = fenY,
                    onComplete = { showAddExamDialog = false }
                )
            }
        )
    }

    if (showRemindersDialog) {
        StudyReminderDialog(
            onDismiss = { showRemindersDialog = false },
            onRemindersChanged = { enabled -> remindersEnabled = enabled }
        )
    }
}
