package com.example.wxtest.Provider;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.wxtest.Util.AppChecker;
import com.example.wxtest.Util.XLog;
import com.example.wxtest.service.WxTestServer;

public class AppProvider extends ContentProvider {
    static {
        System.loadLibrary("envcheck");
    }

    @Override
    public boolean onCreate() {
        startWxTestService();
        AppChecker.checkReflectionSupport();
        return true;
    }
    private void startWxTestService() {
        if (getContext() != null) {
            Intent intent = new Intent(getContext(), WxTestServer.class);
            getContext().startService(intent);
        }
    }
    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection, @Nullable String[] selectionArgs, @Nullable String sortOrder) {
        return null;
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        return "";
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        return null;
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values, @Nullable String selection, @Nullable String[] selectionArgs) {
        return 0;
    }

}
