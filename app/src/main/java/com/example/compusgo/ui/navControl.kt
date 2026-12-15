package com.example.compusgo.ui

import com.example.compusgo.RoomDB.DatabaseProvider
import com.example.compusgo.RoomDB.StudentRepository
import com.example.compusgo.viewmodel.LoginViewModel
import com.example.compusgo.RoomDB.LoginViewModelFactory
import com.example.compusgo.viewmodel.Status
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.compusgo.ui.VerifyOTP
import com.example.compusgo.viewmodel.BookStorViweModel
import com.example.compusgo.viewmodel.*
import com.example.compusgo.repository.AttendanceRepository
import com.example.compusgo.repository.RetrofitClient
import com.example.compusgo.viewmodel.AttendanceViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.compusgo.data.dto.AttendanceSummaryRequest


@Composable
fun AppNav() {

    val cartViewModel: CartViewModel = viewModel()
    val bookViewModel: BookStorViweModel = viewModel()

    val navController = rememberNavController()
    val context = LocalContext.current

    // Existing login repository
    val repository = remember {
        StudentRepository(
            DatabaseProvider.getDatabase(context).studentDao()
        )
    }

    val factory = remember {
        LoginViewModelFactory(repository)
    }

    val viewModel: LoginViewModel = viewModel(
        factory = factory
    )

    // NEW: Attendance repository
    val attendanceRepository = remember {
        AttendanceRepository(
            RetrofitClient.attendanceApi,
            RetrofitClient.attendanceSummaryApi
        )
    }

    // NEW: Attendance ViewModel factory
    val attendanceFactory = remember {
        object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {
                if (modelClass.isAssignableFrom(AttendanceViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return AttendanceViewModel(attendanceRepository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }

    // NEW: Attendance ViewModel
    val attendanceViewModel: AttendanceViewModel = viewModel(
        factory = attendanceFactory
    )

    NavHost(
        navController = navController,
        startDestination = "splash",

        // New screen enters from right
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(550)
            )
        },

        // Previous screen leaves to left
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(550)
            )
        },

        // Back navigation
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(550)
            )
        },

        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(550)
            )
        }

    ) {

        composable("splash") {
            SplashScreen(
                navController = navController,
                viewModel = viewModel
            )
        }

        composable("login") {
            LoginScreen(navController, viewModel)
        }

        composable("register") {
            RegisterUser(navController, viewModel)
        }

        composable("home") {
            if (Status.isLoggedIn) {
                HomeScreen(navController)
            } else {
                LoginScreen(navController, viewModel)
            }
        }
        composable("food") {
            FoodScreen(
                navController = navController,
                cartViewModel = cartViewModel
            )
        }

        composable("cart") {
            CartScreen(
                navController = navController,
                cartViewModel = cartViewModel
            )
        }
        composable("book") {
            BookStoreScreen(
                navController = navController,
                bookViewModel = bookViewModel
            )
        }

        composable("book_cart") {
            BookCartScreen(
                navController = navController,
                viewModel = bookViewModel
            )
        }
        composable("qr") {
            QRScannerScreen(
                navController = navController,
                attendanceViewModel = attendanceViewModel,
                studentRepository = repository
            )
        }
        composable("verify") {
            VerifyEmailScreen(navController,viewModel)
        }
        composable("VerifyOTP"){
            VerifyOTP(navController,viewModel)
        }

        composable("attendance") {
            AttendanceScreen(
                navController = navController,
                attendanceViewModel = attendanceViewModel,
                studentRepository = repository
            )
        }

    }
}
