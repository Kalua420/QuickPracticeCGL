package com.deadx.sscquickpractice;

import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.deadx.sscquickpractice.ui.home.HomeFragment;
import com.deadx.sscquickpractice.ui.practice.PracticeHubFragment;
import com.deadx.sscquickpractice.ui.progress.ProgressFragment;
import com.deadx.sscquickpractice.ui.study.StudyLibraryFragment;
import com.deadx.sscquickpractice.util.SubjectCategory;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final String KEY_NAV_STACK = "key_nav_stack";
    private static final long DOUBLE_BACK_EXIT_WINDOW_MS = 2000L;

    private BottomNavigationView bottomNav;
    private ArrayList<Integer> navBackStack = new ArrayList<>();
    private boolean updatingNavFromBack;
    private long lastBackPressTime;
    private Toast exitToast;

    @Nullable
    private SubjectCategory pendingStudySubject;
    @Nullable
    private String pendingPracticeModule;
    @Nullable
    private String pendingPracticeCategoryId;
    @Nullable
    private String pendingPracticeMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        if (savedInstanceState != null) {
            ArrayList<Integer> restored = savedInstanceState.getIntegerArrayList(KEY_NAV_STACK);
            if (restored != null && !restored.isEmpty()) {
                navBackStack = new ArrayList<>(restored);
            }
        }
        if (navBackStack.isEmpty()) {
            navBackStack.add(R.id.nav_home);
        }

        bottomNav = findViewById(R.id.bottom_nav);
        View root = findViewById(R.id.main);

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            bottomNav.setPadding(
                    bottomNav.getPaddingLeft(),
                    bottomNav.getPaddingTop(),
                    bottomNav.getPaddingRight(),
                    bars.bottom);
            return insets;
        });

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (!updatingNavFromBack) {
                pushTabToStack(id);
            }
            showTabFragment(id);
            lastBackPressTime = 0L;
            return true;
        });

        bottomNav.setOnItemReselectedListener(item -> {
            // Keep current fragment when tapping the active tab.
        });

        if (getSupportFragmentManager().findFragmentById(R.id.fragment_container) == null) {
            showTabFragment(R.id.nav_home);
            updatingNavFromBack = true;
            bottomNav.setSelectedItemId(R.id.nav_home);
            updatingNavFromBack = false;
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (navBackStack.size() > 1) {
                    navBackStack.remove(navBackStack.size() - 1);
                    int previousTabId = navBackStack.get(navBackStack.size() - 1);
                    updatingNavFromBack = true;
                    bottomNav.setSelectedItemId(previousTabId);
                    updatingNavFromBack = false;
                    return;
                }

                int currentTabId = bottomNav.getSelectedItemId();
                if (currentTabId != R.id.nav_home) {
                    navBackStack.clear();
                    navBackStack.add(R.id.nav_home);
                    updatingNavFromBack = true;
                    bottomNav.setSelectedItemId(R.id.nav_home);
                    updatingNavFromBack = false;
                    return;
                }

                long now = SystemClock.elapsedRealtime();
                if (now - lastBackPressTime <= DOUBLE_BACK_EXIT_WINDOW_MS) {
                    if (exitToast != null) {
                        exitToast.cancel();
                    }
                    finish();
                } else {
                    lastBackPressTime = now;
                    if (exitToast != null) {
                        exitToast.cancel();
                    }
                    exitToast = Toast.makeText(
                            MainActivity.this,
                            R.string.press_back_again_to_exit,
                            Toast.LENGTH_SHORT
                    );
                    exitToast.show();
                }
            }
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putIntegerArrayList(KEY_NAV_STACK, navBackStack);
    }

    @Override
    protected void onDestroy() {
        if (exitToast != null) {
            exitToast.cancel();
        }
        super.onDestroy();
    }

    public void openTab(@IdRes int itemId) {
        bottomNav.setSelectedItemId(itemId);
    }

    public void openStudySubject(@Nullable SubjectCategory subject) {
        pendingStudySubject = subject;
        if (bottomNav.getSelectedItemId() == R.id.nav_study) {
            Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
            if (current instanceof StudyLibraryFragment) {
                ((StudyLibraryFragment) current).applySubjectFilter(subject);
                pendingStudySubject = null;
                return;
            }
        }
        bottomNav.setSelectedItemId(R.id.nav_study);
    }

    public void openPracticeTab(@Nullable String module,
                                @Nullable String categoryId,
                                @Nullable String mode) {
        pendingPracticeModule = module;
        pendingPracticeCategoryId = categoryId;
        pendingPracticeMode = mode;
        if (bottomNav.getSelectedItemId() == R.id.nav_practice) {
            Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
            if (current instanceof PracticeHubFragment) {
                ((PracticeHubFragment) current).applySelection(module, categoryId, mode);
                pendingPracticeModule = null;
                pendingPracticeCategoryId = null;
                pendingPracticeMode = null;
                return;
            }
        }
        bottomNav.setSelectedItemId(R.id.nav_practice);
    }

    private void pushTabToStack(@IdRes int tabId) {
        if (tabId == R.id.nav_home) {
            navBackStack.clear();
            navBackStack.add(R.id.nav_home);
            return;
        }
        if (navBackStack.isEmpty() || navBackStack.get(0) != R.id.nav_home) {
            navBackStack.add(0, R.id.nav_home);
        }
        navBackStack.remove(Integer.valueOf(tabId));
        navBackStack.add(tabId);
    }

    private void showTabFragment(@IdRes int tabId) {
        if (tabId == R.id.nav_study) {
            SubjectCategory subject = pendingStudySubject;
            pendingStudySubject = null;
            show(StudyLibraryFragment.newInstance(subject));
        } else if (tabId == R.id.nav_practice) {
            String module = pendingPracticeModule;
            String catId = pendingPracticeCategoryId;
            String mode = pendingPracticeMode;
            pendingPracticeModule = null;
            pendingPracticeCategoryId = null;
            pendingPracticeMode = null;
            show(PracticeHubFragment.newInstance(module, catId, mode));
        } else if (tabId == R.id.nav_progress) {
            show(new ProgressFragment());
        } else {
            show(new HomeFragment());
        }
    }

    private void show(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
