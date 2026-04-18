import os

files = {
    'app/src/main/res/values/colors.xml': """<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Fintech Colors -->
    <color name="primary">#2563EB</color> <!-- Blue 600 -->
    <color name="primaryContainer">#DBEAFE</color> <!-- Blue 100 -->
    <color name="onPrimaryContainer">#1D4ED8</color> <!-- Blue 700 -->
    
    <color name="secondary">#10B981</color> <!-- Emerald 500 -->
    <color name="secondaryVariant">#059669</color> <!-- Emerald 600 -->
    
    <color name="background">#F8FAFC</color> <!-- Slate 50 -->
    <color name="surface">#FFFFFF</color>
    
    <color name="error">#EF4444</color>
    <color name="onError">#FFFFFF</color>
    
    <color name="textPrimary">#1E293B</color> <!-- Slate 800 -->
    <color name="textSecondary">#64748B</color> <!-- Slate 500 -->
    <color name="textHint">#94A3B8</color> <!-- Slate 400 -->

    <!-- Card Backgrounds for Categories -->
    <color name="catFood">#FECACA</color>
    <color name="catTravel">#BAE6FD</color>
    <color name="catShopping">#FDE047</color>
    <color name="catBills">#E9D5FF</color>
    
    <!-- Gradients / UI -->
    <color name="cardShadow">#1A000000</color>
    <color name="divider">#E2E8F0</color>
</resources>
""",
    'app/src/main/res/values-night/colors.xml': """<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Fintech Colors Dark -->
    <color name="primary">#3B82F6</color>
    <color name="primaryContainer">#1E3A8A</color>
    <color name="onPrimaryContainer">#DBEAFE</color>
    
    <color name="secondary">#34D399</color>
    <color name="secondaryVariant">#059669</color>
    
    <color name="background">#0F172A</color> <!-- Slate 900 -->
    <color name="surface">#1E293B</color> <!-- Slate 800 -->
    
    <color name="error">#F87171</color>
    <color name="onError">#000000</color>
    
    <color name="textPrimary">#F8FAFC</color>
    <color name="textSecondary">#94A3B8</color>
    <color name="textHint">#64748B</color>

    <color name="divider">#334155</color>
</resources>
""",
    'app/src/main/res/values/themes.xml': """<resources xmlns:tools="http://schemas.android.com/tools">
    <style name="Base.Theme.ExpenseTracker" parent="Theme.Material3.DayNight.NoActionBar">
        <!-- Colors -->
        <item name="colorPrimary">@color/primary</item>
        <item name="colorPrimaryContainer">@color/primaryContainer</item>
        <item name="colorOnPrimaryContainer">@color/onPrimaryContainer</item>
        
        <item name="colorSecondary">@color/secondary</item>
        <item name="colorSecondaryVariant">@color/secondaryVariant</item>
        
        <item name="android:windowBackground">@color/background</item>
        <item name="colorSurface">@color/surface</item>
        <item name="colorOnSurface">@color/textPrimary</item>
        <item name="colorOnBackground">@color/textPrimary</item>
        
        <item name="colorError">@color/error</item>
        <item name="colorOnError">@color/onError</item>
    </style>

    <style name="Theme.ExpenseTracker" parent="Base.Theme.ExpenseTracker" />
    
    <style name="CardViewStyle" parent="Widget.Material3.CardView.Elevated">
        <item name="cardBackgroundColor">@color/surface</item>
        <item name="cardElevation">0dp</item>
        <item name="cardCornerRadius">16dp</item>
        <item name="strokeWidth">1dp</item>
        <item name="strokeColor">@color/divider</item>
    </style>
</resources>
""",
    'app/src/main/AndroidManifest.xml': """<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <application
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.ExpenseTracker"
        tools:targetApi="31">
        
        <activity
            android:name=".ui.auth.LoginActivity"
            android:exported="true"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <activity android:name=".ui.auth.SignupActivity" android:windowSoftInputMode="adjustResize"/>
        <activity android:name=".ui.main.MainActivity" android:windowSoftInputMode="adjustResize"/>
        
    </application>

</manifest>
""",
    'app/build.gradle.kts': """plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.expensetracker"

    compileSdk = 34

    defaultConfig {
        applicationId = "com.expensetracker"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // Room
    implementation("androidx.room:room-runtime:2.6.1")
    annotationProcessor("androidx.room:room-compiler:2.6.1")
    
    // UI Helpers
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    
    // Chart
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")
    
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
""",
    'app/src/main/res/layout/activity_login.xml': """<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?android:attr/windowBackground"
    android:padding="24dp">

    <TextView
        android:id="@+id/tvWelcome"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Welcome Back"
        android:textSize="32sp"
        android:textStyle="bold"
        android:textColor="?attr/colorOnBackground"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        android:layout_marginTop="64dp"/>

    <TextView
        android:id="@+id/tvSubtitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Sign in to continue"
        android:textSize="16sp"
        android:textColor="@color/textSecondary"
        app:layout_constraintTop_toBottomOf="@id/tvWelcome"
        app:layout_constraintStart_toStartOf="parent"
        android:layout_marginTop="8dp"/>

    <com.google.android.material.textfield.TextInputLayout
        android:id="@+id/tilEmail"
        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Email"
        app:layout_constraintTop_toBottomOf="@id/tvSubtitle"
        android:layout_marginTop="48dp">

        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/etEmail"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:inputType="textEmailAddress" />
    </com.google.android.material.textfield.TextInputLayout>

    <com.google.android.material.textfield.TextInputLayout
        android:id="@+id/tilPassword"
        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Password"
        app:passwordToggleEnabled="true"
        app:layout_constraintTop_toBottomOf="@id/tilEmail"
        android:layout_marginTop="16dp">

        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/etPassword"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:inputType="textPassword" />
    </com.google.android.material.textfield.TextInputLayout>

    <com.google.android.material.button.MaterialButton
        android:id="@+id/btnLogin"
        android:layout_width="match_parent"
        android:layout_height="56dp"
        android:text="Login"
        android:textSize="16sp"
        app:cornerRadius="12dp"
        app:layout_constraintTop_toBottomOf="@id/tilPassword"
        android:layout_marginTop="32dp"/>

    <LinearLayout
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        app:layout_constraintTop_toBottomOf="@id/btnLogin"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_marginTop="24dp">

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Don't have an account? "
            android:textColor="@color/textSecondary" />

        <TextView
            android:id="@+id/tvSignup"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Sign up"
            android:textColor="?attr/colorPrimary"
            android:textStyle="bold" />
    </LinearLayout>

</androidx.constraintlayout.widget.ConstraintLayout>
""",
    'app/src/main/res/layout/activity_signup.xml': """<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?android:attr/windowBackground"
    android:padding="24dp">

    <TextView
        android:id="@+id/tvCreate"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Create Account"
        android:textSize="32sp"
        android:textStyle="bold"
        android:textColor="?attr/colorOnBackground"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        android:layout_marginTop="64dp"/>

    <com.google.android.material.textfield.TextInputLayout
        android:id="@+id/tilName"
        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Full Name"
        app:layout_constraintTop_toBottomOf="@id/tvCreate"
        android:layout_marginTop="48dp">

        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/etName"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:inputType="textPersonName" />
    </com.google.android.material.textfield.TextInputLayout>

    <com.google.android.material.textfield.TextInputLayout
        android:id="@+id/tilEmail"
        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Email"
        app:layout_constraintTop_toBottomOf="@id/tilName"
        android:layout_marginTop="16dp">

        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/etEmail"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:inputType="textEmailAddress" />
    </com.google.android.material.textfield.TextInputLayout>

    <com.google.android.material.textfield.TextInputLayout
        android:id="@+id/tilPassword"
        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Password"
        app:passwordToggleEnabled="true"
        app:layout_constraintTop_toBottomOf="@id/tilEmail"
        android:layout_marginTop="16dp">

        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/etPassword"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:inputType="textPassword" />
    </com.google.android.material.textfield.TextInputLayout>

    <com.google.android.material.button.MaterialButton
        android:id="@+id/btnSignup"
        android:layout_width="match_parent"
        android:layout_height="56dp"
        android:text="Sign Up"
        android:textSize="16sp"
        app:cornerRadius="12dp"
        app:layout_constraintTop_toBottomOf="@id/tilPassword"
        android:layout_marginTop="32dp"/>

    <LinearLayout
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        app:layout_constraintTop_toBottomOf="@id/btnSignup"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_marginTop="24dp">

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Already have an account? "
            android:textColor="@color/textSecondary" />

        <TextView
            android:id="@+id/tvLogin"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Login"
            android:textColor="?attr/colorPrimary"
            android:textStyle="bold" />
    </LinearLayout>

</androidx.constraintlayout.widget.ConstraintLayout>
""",
    'app/src/main/res/layout/activity_main.xml': """<?xml version="1.0" encoding="utf-8"?>
<androidx.coordinatorlayout.widget.CoordinatorLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?android:attr/windowBackground">

    <com.google.android.material.appbar.AppBarLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:background="@android:color/transparent"
        app:elevation="0dp">

        <androidx.appcompat.widget.Toolbar
            android:id="@+id/toolbar"
            android:layout_width="match_parent"
            android:layout_height="?attr/actionBarSize">
            
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:orientation="horizontal"
                android:gravity="center_vertical"
                android:paddingEnd="16dp">
                
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:orientation="vertical">
                    
                    <TextView
                        android:id="@+id/tvGreeting"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="Good Evening,"
                        android:textColor="@color/textSecondary"
                        android:textSize="14sp" />
                        
                    <TextView
                        android:id="@+id/tvUserName"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="User"
                        android:textColor="?attr/colorOnBackground"
                        android:textStyle="bold"
                        android:textSize="18sp" />
                </LinearLayout>
                
                <ImageView
                    android:id="@+id/btnLogout"
                    android:layout_width="24dp"
                    android:layout_height="24dp"
                    android:src="@android:drawable/ic_menu_close_clear_cancel"
                    android:contentDescription="Logout"
                    app:tint="?attr/colorOnBackground"/>
            </LinearLayout>
            
        </androidx.appcompat.widget.Toolbar>
    </com.google.android.material.appbar.AppBarLayout>

    <androidx.core.widget.NestedScrollView
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        app:layout_behavior="@string/appbar_scrolling_view_behavior">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="16dp">

            <!-- Total Balance Card -->
            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                style="@style/CardViewStyle"
                app:cardBackgroundColor="?attr/colorPrimary"
                android:layout_marginBottom="24dp">
                
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="24dp">
                    
                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="Total Balance"
                        android:textColor="@color/surface"
                        android:alpha="0.8"
                        android:textSize="14sp"/>
                        
                    <TextView
                        android:id="@+id/tvTotalBalance"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="₹0.00"
                        android:textColor="@color/surface"
                        android:textStyle="bold"
                        android:textSize="36sp"
                        android:layout_marginTop="8dp"/>
                        
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Analytics"
                android:textSize="18sp"
                android:textStyle="bold"
                android:textColor="?attr/colorOnBackground"
                android:layout_marginBottom="16dp"/>

            <!-- Chart Card -->
            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                style="@style/CardViewStyle"
                android:layout_marginBottom="24dp">
                
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="16dp">
                    
                    <com.github.mikephil.charting.charts.PieChart
                        android:id="@+id/pieChart"
                        android:layout_width="match_parent"
                        android:layout_height="200dp" />
                        
                    <TextView
                        android:id="@+id/tvTopExpense"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:text="You spent most on Food"
                        android:textAlignment="center"
                        android:textColor="@color/textSecondary"
                        android:layout_marginTop="8dp"/>
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Recent Transactions"
                android:textSize="18sp"
                android:textStyle="bold"
                android:textColor="?attr/colorOnBackground"
                android:layout_marginBottom="16dp"/>

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/recyclerView"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:nestedScrollingEnabled="false"
                tools:listitem="@layout/item_expense" />
                
            <TextView
                android:id="@+id/tvEmpty"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="No expenses yet. Add one!"
                android:textAlignment="center"
                android:textColor="@color/textHint"
                android:padding="32dp"
                android:visibility="gone"/>

        </LinearLayout>
    </androidx.core.widget.NestedScrollView>

    <com.google.android.material.floatingactionbutton.FloatingActionButton
        android:id="@+id/fab"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="bottom|end"
        android:layout_margin="24dp"
        android:src="@android:drawable/ic_input_add"
        app:backgroundTint="?attr/colorPrimary"
        app:tint="@color/surface"
        android:contentDescription="Add Expense"/>

</androidx.coordinatorlayout.widget.CoordinatorLayout>
""",
    'app/src/main/res/layout/item_expense.xml': """<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    style="@style/CardViewStyle"
    android:layout_marginBottom="12dp">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:padding="16dp">

        <FrameLayout
            android:id="@+id/iconContainer"
            android:layout_width="48dp"
            android:layout_height="48dp"
            android:background="@drawable/circle_bg"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintBottom_toBottomOf="parent">
            
            <TextView
                android:id="@+id/tvIcon"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_gravity="center"
                android:text="F"
                android:textColor="?attr/colorPrimary"
                android:textSize="20sp"
                android:textStyle="bold" />
        </FrameLayout>

        <TextView
            android:id="@+id/tvCategory"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:text="Food"
            android:textSize="16sp"
            android:textStyle="bold"
            android:textColor="?attr/colorOnBackground"
            app:layout_constraintStart_toEndOf="@id/iconContainer"
            app:layout_constraintTop_toTopOf="parent"
            android:layout_marginStart="16dp" />

        <TextView
            android:id="@+id/tvNote"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:text="Lunch at KFC"
            android:textSize="14sp"
            android:textColor="@color/textSecondary"
            app:layout_constraintStart_toEndOf="@id/iconContainer"
            app:layout_constraintTop_toBottomOf="@id/tvCategory"
            android:layout_marginStart="16dp" 
            android:layout_marginTop="4dp"/>

        <TextView
            android:id="@+id/tvAmount"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="-₹150"
            android:textSize="16sp"
            android:textStyle="bold"
            android:textColor="@color/error"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="parent" />

        <TextView
            android:id="@+id/tvDate"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Today"
            android:textSize="12sp"
            android:textColor="@color/textHint"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toBottomOf="@id/tvAmount"
            android:layout_marginTop="4dp"/>

    </androidx.constraintlayout.widget.ConstraintLayout>

</com.google.android.material.card.MaterialCardView>
""",
    'app/src/main/res/drawable/circle_bg.xml': """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <solid android:color="?attr/colorPrimaryContainer" />
</shape>
""",
    'app/src/main/res/layout/bottom_sheet_expense.xml': """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:background="@drawable/bottom_sheet_bg"
    android:padding="24dp">

    <View
        android:layout_width="40dp"
        android:layout_height="4dp"
        android:background="#E0E0E0"
        android:layout_gravity="center_horizontal"
        android:layout_marginBottom="24dp"/>

    <TextView
        android:id="@+id/tvSheetTitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Add Expense"
        android:textSize="20sp"
        android:textStyle="bold"
        android:textColor="?attr/colorOnBackground"
        android:layout_marginBottom="24dp"/>

    <com.google.android.material.textfield.TextInputLayout
        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Amount (₹)"
        android:layout_marginBottom="16dp">

        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/etAmount"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:inputType="numberDecimal"
            android:textSize="24sp"
            android:textStyle="bold"/>
    </com.google.android.material.textfield.TextInputLayout>

    <com.google.android.material.textfield.TextInputLayout
        style="@style/Widget.Material3.TextInputLayout.OutlinedBox.ExposedDropdownMenu"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Category"
        android:layout_marginBottom="16dp">

        <AutoCompleteTextView
            android:id="@+id/actCategory"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:inputType="none" />
    </com.google.android.material.textfield.TextInputLayout>

    <com.google.android.material.textfield.TextInputLayout
        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Note"
        android:layout_marginBottom="24dp">

        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/etNote"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:inputType="textCapSentences" />
    </com.google.android.material.textfield.TextInputLayout>

    <com.google.android.material.button.MaterialButton
        android:id="@+id/btnSave"
        android:layout_width="match_parent"
        android:layout_height="56dp"
        android:text="Save Expense"
        android:textSize="16sp"
        app:cornerRadius="12dp" />

</LinearLayout>
""",
    'app/src/main/res/drawable/bottom_sheet_bg.xml': """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="?attr/colorSurface" />
    <corners
        android:topLeftRadius="24dp"
        android:topRightRadius="24dp" />
</shape>
""",
    'app/src/main/java/com/expensetracker/model/User.java': """package com.expensetracker.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {
    @PrimaryKey(autoGenerate = true)
    public int id;
    
    public String name;
    public String email;
    public String password;
}
""",
    'app/src/main/java/com/expensetracker/model/Expense.java': """package com.expensetracker.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "expenses")
public class Expense {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int userId;
    public double amount;
    public String category;
    public String note;
    public long timestamp;
}
""",
    'app/src/main/java/com/expensetracker/dao/UserDao.java': """package com.expensetracker.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.expensetracker.model.User;

@Dao
public interface UserDao {
    @Insert
    long insert(User user);
    
    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    User login(String email, String password);
    
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    User getUser(int id);
    
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User getByEmail(String email);
}
""",
    'app/src/main/java/com/expensetracker/dao/ExpenseDao.java': """package com.expensetracker.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.expensetracker.model.Expense;

import java.util.List;

@Dao
public interface ExpenseDao {

    @Insert
    void insert(Expense expense);
    
    @Update
    void update(Expense expense);
    
    @Delete
    void delete(Expense expense);

    @Query("SELECT * FROM expenses WHERE userId = :uId ORDER BY timestamp DESC")
    List<Expense> getAllForUser(int uId);
    
    @Query("SELECT category, SUM(amount) as total FROM expenses WHERE userId = :uId GROUP BY category ORDER BY total DESC")
    List<CategoryStat> getStats(int uId);
    
    class CategoryStat {
        public String category;
        public double total;
    }
}
""",
    'app/src/main/java/com/expensetracker/database/AppDatabase.java': """package com.expensetracker.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.expensetracker.dao.ExpenseDao;
import com.expensetracker.dao.UserDao;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;

@Database(entities = {Expense.class, User.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract ExpenseDao expenseDao();
    public abstract UserDao userDao();
    
    private static volatile AppDatabase INSTANCE;
    
    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "expense-db")
                            .fallbackToDestructiveMigration()
                            .allowMainThreadQueries()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
""",
    'app/src/main/java/com/expensetracker/auth/SessionManager.java': """package com.expensetracker.auth;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "ExpenseSession";
    private static final String KEY_USER_ID = "userid";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";

    private SharedPreferences pref;
    private SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void createSession(int userId) {
        editor.putInt(KEY_USER_ID, userId);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public int getUserId() {
        return pref.getInt(KEY_USER_ID, -1);
    }

    public void logout() {
        editor.clear();
        editor.apply();
    }
}
""",
    'app/src/main/java/com/expensetracker/utils/DateUtils.java': """package com.expensetracker.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DateUtils {
    public static String formatTimestamp(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }
}
""",
    'app/src/main/java/com/expensetracker/ui/auth/LoginActivity.java': """package com.expensetracker.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.expensetracker.R;
import com.expensetracker.auth.SessionManager;
import com.expensetracker.database.AppDatabase;
import com.expensetracker.model.User;
import com.expensetracker.ui.main.MainActivity;

public class LoginActivity extends AppCompatActivity {
    
    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvSignup;
    private AppDatabase db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        session = new SessionManager(this);
        if (session.isLoggedIn()) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }
        
        setContentView(R.layout.activity_login);
        
        db = AppDatabase.getDatabase(this);
        
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvSignup = findViewById(R.id.tvSignup);
        
        btnLogin.setOnClickListener(v -> login());
        tvSignup.setOnClickListener(v -> {
            startActivity(new Intent(this, SignupActivity.class));
            finish();
        });
    }
    
    private void login() {
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();
        
        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }
        
        try {
            User u = db.userDao().login(email, pass);
            if (u != null) {
                session.createSession(u.id);
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
""",
    'app/src/main/java/com/expensetracker/ui/auth/SignupActivity.java': """package com.expensetracker.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.expensetracker.R;
import com.expensetracker.auth.SessionManager;
import com.expensetracker.database.AppDatabase;
import com.expensetracker.model.User;
import com.expensetracker.ui.main.MainActivity;

public class SignupActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword;
    private Button btnSignup;
    private TextView tvLogin;
    private AppDatabase db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);
        
        session = new SessionManager(this);
        db = AppDatabase.getDatabase(this);
        
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnSignup = findViewById(R.id.btnSignup);
        tvLogin = findViewById(R.id.tvLogin);
        
        btnSignup.setOnClickListener(v -> signup());
        tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void signup() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            User existing = db.userDao().getByEmail(email);
            if (existing != null) {
                Toast.makeText(this, "Email already exists", Toast.LENGTH_SHORT).show();
                return;
            }

            User u = new User();
            u.name = name;
            u.email = email;
            u.password = pass;
            
            long id = db.userDao().insert(u);
            if (id > 0) {
                session.createSession((int)id);
                startActivity(new Intent(this, MainActivity.class));
                finish();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
""",
    'app/src/main/java/com/expensetracker/ui/main/ExpenseBottomSheet.java': """package com.expensetracker.ui.main;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.expensetracker.R;
import com.expensetracker.auth.SessionManager;
import com.expensetracker.database.AppDatabase;
import com.expensetracker.model.Expense;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class ExpenseBottomSheet extends BottomSheetDialogFragment {

    private EditText etAmount, etNote;
    private AutoCompleteTextView actCategory;
    private Button btnSave;
    private TextView tvSheetTitle;
    
    private AppDatabase db;
    private SessionManager session;
    private Expense expenseToEdit = null;
    private Runnable onSaveCallback;
    
    public ExpenseBottomSheet(Expense e, Runnable callback) {
        this.expenseToEdit = e;
        this.onSaveCallback = callback;
    }
    
    public ExpenseBottomSheet(Runnable callback) {
        this.onSaveCallback = callback;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_expense, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        db = AppDatabase.getDatabase(requireContext());
        session = new SessionManager(requireContext());
        
        etAmount = view.findViewById(R.id.etAmount);
        etNote = view.findViewById(R.id.etNote);
        actCategory = view.findViewById(R.id.actCategory);
        btnSave = view.findViewById(R.id.btnSave);
        tvSheetTitle = view.findViewById(R.id.tvSheetTitle);
        
        String[] categories = {"Food", "Travel", "Shopping", "Bills", "Health", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, categories);
        actCategory.setAdapter(adapter);
        
        if (expenseToEdit != null) {
            tvSheetTitle.setText("Edit Expense");
            etAmount.setText(String.valueOf(expenseToEdit.amount));
            etNote.setText(expenseToEdit.note);
            actCategory.setText(expenseToEdit.category, false);
            btnSave.setText("Update");
        }
        
        btnSave.setOnClickListener(v -> saveExpense());
    }

    private void saveExpense() {
        String amountStr = etAmount.getText().toString().trim();
        String cat = actCategory.getText().toString().trim();
        String note = etNote.getText().toString().trim();
        
        if (amountStr.isEmpty() || cat.isEmpty()) {
            Toast.makeText(requireContext(), "Amount and Category are required", Toast.LENGTH_SHORT).show();
            return;
        }
        
        try {
            double amt = Double.parseDouble(amountStr);
            if (amt <= 0) {
                Toast.makeText(requireContext(), "Invalid amount", Toast.LENGTH_SHORT).show();
                return;
            }
            
            Expense e = (expenseToEdit != null) ? expenseToEdit : new Expense();
            e.amount = amt;
            e.category = cat;
            e.note = note;
            e.userId = session.getUserId();
            
            if (expenseToEdit == null) {
                e.timestamp = System.currentTimeMillis();
                db.expenseDao().insert(e);
            } else {
                db.expenseDao().update(e);
            }
            
            if (onSaveCallback != null) onSaveCallback.run();
            dismiss();
            
        } catch (NumberFormatException ex) {
            Toast.makeText(requireContext(), "Invalid number format", Toast.LENGTH_SHORT).show();
        } catch (Exception ex) {
            Toast.makeText(requireContext(), "Database error", Toast.LENGTH_SHORT).show();
        }
    }
}
""",
    'app/src/main/java/com/expensetracker/ui/main/ExpenseAdapter.java': """package com.expensetracker.ui.main;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.expensetracker.R;
import com.expensetracker.model.Expense;
import com.expensetracker.utils.DateUtils;

import java.util.List;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    private List<Expense> list;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onLongClick(Expense e);
    }

    public ExpenseAdapter(List<Expense> list, OnItemClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    public Expense getExpenseAt(int position) {
        return list.get(position);
    }
    
    public void setExpenses(List<Expense> expenses) {
        this.list = expenses;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense e = list.get(position);
        holder.tvCategory.setText(e.category);
        holder.tvAmount.setText(String.format("-₹%.2f", e.amount));
        holder.tvNote.setText(e.note.isEmpty() ? "No Note" : e.note);
        holder.tvIcon.setText(String.valueOf(e.category.charAt(0)).toUpperCase());
        holder.tvDate.setText(DateUtils.formatTimestamp(e.timestamp));

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onLongClick(e);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory, tvAmount, tvNote, tvIcon, tvDate;
        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvNote = itemView.findViewById(R.id.tvNote);
            tvIcon = itemView.findViewById(R.id.tvIcon);
            tvDate = itemView.findViewById(R.id.tvDate);
        }
    }
}
""",
    'app/src/main/java/com/expensetracker/ui/main/MainActivity.java': """package com.expensetracker.ui.main;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.expensetracker.R;
import com.expensetracker.auth.SessionManager;
import com.expensetracker.dao.ExpenseDao;
import com.expensetracker.database.AppDatabase;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import com.expensetracker.ui.auth.LoginActivity;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private AppDatabase db;
    private SessionManager session;
    private RecyclerView recyclerView;
    private ExpenseAdapter adapter;
    private TextView tvTotalBalance, tvEmpty, tvTopExpense, tvUserName;
    private PieChart pieChart;
    private List<Expense> expenses = new ArrayList<>();
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        setContentView(R.layout.activity_main);

        session = new SessionManager(this);
        if (!session.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        db = AppDatabase.getDatabase(this);
        
        initViews();
        setupRecyclerView();
        loadData();

        findViewById(R.id.fab).setOnClickListener(v -> showBottomSheet(null));
        findViewById(R.id.btnLogout).setOnClickListener(v -> logout());
        
        try {
            User u = db.userDao().getUser(session.getUserId());
            if (u != null) tvUserName.setText(u.name);
        } catch (Exception e) {}
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        tvTotalBalance = findViewById(R.id.tvTotalBalance);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvTopExpense = findViewById(R.id.tvTopExpense);
        tvUserName = findViewById(R.id.tvUserName);
        pieChart = findViewById(R.id.pieChart);
        
        pieChart.setUsePercentValues(false);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.TRANSPARENT);
        pieChart.setTransparentCircleColor(Color.WHITE);
        pieChart.setTransparentCircleAlpha(110);
        pieChart.setHoleRadius(58f);
        pieChart.setTransparentCircleRadius(61f);
        pieChart.setDrawCenterText(false);
        pieChart.getLegend().setEnabled(false);
    }

    private void setupRecyclerView() {
        adapter = new ExpenseAdapter(expenses, this::showBottomSheet);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Swipe to Delete
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(RecyclerView r, RecyclerView.ViewHolder v, RecyclerView.ViewHolder t) { return false; }

            @Override
            public void onSwiped(RecyclerView.ViewHolder v, int dir) {
                int pos = v.getAdapterPosition();
                Expense e = adapter.getExpenseAt(pos);
                try {
                    db.expenseDao().delete(e);
                    Toast.makeText(MainActivity.this, "Expense deleted", Toast.LENGTH_SHORT).show();
                    loadData();
                } catch (Exception ex) {
                    Toast.makeText(MainActivity.this, "Failed to delete", Toast.LENGTH_SHORT).show();
                    adapter.notifyItemChanged(pos);
                }
            }
        }).attachToRecyclerView(recyclerView);
    }

    private void loadData() {
        try {
            int uid = session.getUserId();
            expenses = db.expenseDao().getAllForUser(uid);
            adapter.setExpenses(expenses);
            
            if (expenses.isEmpty()) {
                tvEmpty.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
                pieChart.setVisibility(View.GONE);
                tvTopExpense.setText("No expenses yet");
                tvTotalBalance.setText("₹0.00");
                return;
            } else {
                tvEmpty.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
                pieChart.setVisibility(View.VISIBLE);
                pieChart.invalidate();
            }

            double total = 0;
            for (Expense e : expenses) total += e.amount;
            tvTotalBalance.setText(String.format("₹%.2f", total));
            
            setupChart(uid);
            
        } catch (Exception e) {
            Toast.makeText(this, "Error loading data", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupChart(int uid) {
        List<ExpenseDao.CategoryStat> stats = db.expenseDao().getStats(uid);
        if (stats == null || stats.isEmpty()) return;
        
        tvTopExpense.setText("You spent most on " + stats.get(0).category);
        
        ArrayList<PieEntry> entries = new ArrayList<>();
        for (ExpenseDao.CategoryStat s : stats) {
            entries.add(new PieEntry((float)s.total, s.category));
        }
        
        PieDataSet dataSet = new PieDataSet(entries, "Expenses");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setDrawValues(false);
        
        pieChart.setData(new PieData(dataSet));
        pieChart.invalidate();
    }

    private void showBottomSheet(Expense e) {
        ExpenseBottomSheet sheet = new ExpenseBottomSheet(e, this::loadData);
        sheet.show(getSupportFragmentManager(), "ExpenseBottomSheet");
    }

    private void logout() {
        session.logout();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
"""
}

os.makedirs('app/src/main/res/values-night', exist_ok=True)
os.makedirs('app/src/main/res/layout', exist_ok=True)
os.makedirs('app/src/main/res/drawable', exist_ok=True)
os.makedirs('app/src/main/java/com/expensetracker/model', exist_ok=True)
os.makedirs('app/src/main/java/com/expensetracker/dao', exist_ok=True)
os.makedirs('app/src/main/java/com/expensetracker/database', exist_ok=True)
os.makedirs('app/src/main/java/com/expensetracker/auth', exist_ok=True)
os.makedirs('app/src/main/java/com/expensetracker/utils', exist_ok=True)
os.makedirs('app/src/main/java/com/expensetracker/ui/auth', exist_ok=True)
os.makedirs('app/src/main/java/com/expensetracker/ui/main', exist_ok=True)

for filepath, content in files.items():
    directory = os.path.dirname(filepath)
    if directory:
        os.makedirs(directory, exist_ok=True)
    with open(filepath, 'w') as f:
        f.write(content)
    print(f"Written: {filepath}")

import shutil

try:
    os.remove('app/src/main/java/com/expensetracker/MainActivity.java')
except:
    pass
try:
    shutil.rmtree('app/src/main/java/com/expensetracker/adapter')
except:
    pass
