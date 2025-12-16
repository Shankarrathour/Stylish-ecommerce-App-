package com.example.stylishapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private TabLayout tabDots;
    private TextView txtStep, txtSkip, btnPrev, btnNext;

    private List<OnboardingItem> list;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding_item);

        viewPager = findViewById(R.id.viewPager);
        tabDots = findViewById(R.id.tabDots);
        txtStep = findViewById(R.id.txtStep);
        txtSkip = findViewById(R.id.txtSkip);
        btnPrev = findViewById(R.id.btnPrev);
        btnNext = findViewById(R.id.btnNext);

        setupOnboardingItems();

        OnboardingAdapter adapter = new OnboardingAdapter(list);
        viewPager.setAdapter(adapter);

        new TabLayoutMediator(tabDots, viewPager,
                (tab, position) -> { /* only dots */ }).attach();

        updateTopAndButtons(0);

        txtSkip.setOnClickListener(v -> finishOnboarding());

        btnPrev.setOnClickListener(v -> {
            int pos = viewPager.getCurrentItem();
            if (pos > 0) viewPager.setCurrentItem(pos - 1);
        });

        btnNext.setOnClickListener(v -> {
            int pos = viewPager.getCurrentItem();
            if (pos < list.size() - 1) {
                viewPager.setCurrentItem(pos + 1);
            } else {
                finishOnboarding();
            }
        });

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateTopAndButtons(position);
            }
        });
    }

    private void setupOnboardingItems() {
        list = new ArrayList<>();
        list.add(new OnboardingItem(
                R.drawable.fashion_shop,
                "Choose Products",
                "Amet minim mollit non deserunt ullamco est sit aliqua dolor do amet sint."
        ));
        list.add(new OnboardingItem(
                R.drawable.make_payment,
                "Make Payment",
                "Velit officia consequat duis enim velit mollit."
        ));
        list.add(new OnboardingItem(
                R.drawable.get_order_3,
                "Get Your Order",
                "Consequat duis enim velit mollit. Amet minim mollit non deserunt."
        ));
    }

    private void updateTopAndButtons(int position) {
        int total = list.size();
        txtStep.setText((position + 1) + "/" + total);

        btnPrev.setVisibility(position == 0 ? View.INVISIBLE : View.VISIBLE);

        if (position == total - 1) {
            btnNext.setText("Get Started");
        } else {
            btnNext.setText("Next");
        }
    }

    private void finishOnboarding() {
        startActivity(new Intent(this, LoginActvity.class));
        finish();
    }
}
