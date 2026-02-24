package com.example.app.ui.hangout;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class HangoutViewModel extends ViewModel {

    private final MutableLiveData<String> mText;

    public HangoutViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("Hangouts will be posted here. Stop asking.");
    }

    public LiveData<String> getText() {
        return mText;
    }
}