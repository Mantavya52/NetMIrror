package com.example.netmirror.util;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

public class Resource<T> {

    public enum Status {
        LOADING,
        SUCCESS,
        ERROR
    }

    @NonNull
    public final Status status;

    @Nullable
    public final T data;

    @Nullable
    public final String message;

    @StringRes
    public final int messageResId;

    private Resource(@NonNull Status status, @Nullable T data,
                     @Nullable String message, @StringRes int messageResId) {
        this.status = status;
        this.data = data;
        this.message = message;
        this.messageResId = messageResId;
    }

    public static <T> Resource<T> loading() {
        return new Resource<>(Status.LOADING, null, null, 0);
    }

    public static <T> Resource<T> success(@Nullable T data) {
        return new Resource<>(Status.SUCCESS, data, null, 0);
    }

    public static <T> Resource<T> error(@NonNull String message) {
        return new Resource<>(Status.ERROR, null, message, 0);
    }

    public static <T> Resource<T> error(@StringRes int messageResId) {
        return new Resource<>(Status.ERROR, null, null, messageResId);
    }
}
