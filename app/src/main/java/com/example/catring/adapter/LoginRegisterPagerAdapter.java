package com.example.catring.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.catring.fragment.LoginFragment;
import com.example.catring.fragment.RegisterFragment;

public class LoginRegisterPagerAdapter extends FragmentStateAdapter {
    
    public LoginRegisterPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }
    
    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == 0) {
            return new LoginFragment();
        } else {
            return new RegisterFragment();
        }
    }
    
    @Override
    public int getItemCount() {
        return 2; // Login and Register tabs
    }
}
