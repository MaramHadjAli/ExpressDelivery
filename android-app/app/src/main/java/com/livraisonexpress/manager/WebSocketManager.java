package com.livraisonexpress.manager;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import ua.naiksoftware.stomp.Stomp;
import ua.naiksoftware.stomp.StompClient;
import ua.naiksoftware.stomp.dto.StompHeader;

public class WebSocketManager {

    private static final String TAG = "WebSocketManager";
    private static final String WS_URL = "ws://192.168.1.19:8080/ws/websocket";
    public static final String TOPIC_MESSAGES = "/topic/messages";
    public static final String TOPIC_LIVRAISONS = "/topic/livraisons";

    private static WebSocketManager instance;
    private StompClient stompClient;
    private CompositeDisposable compositeDisposable;
    private final Gson gson;
    private String currentToken;

    private int retryCount = 0;
    private static final int MAX_RETRY_DELAY = 30000;
    private boolean isReconnecting = false;

    private WebSocketManager() {
        gson = new Gson();
        compositeDisposable = new CompositeDisposable();
    }

    public static synchronized WebSocketManager getInstance() {
        if (instance == null) {
            instance = new WebSocketManager();
        }
        return instance;
    }

    public void init(Context context) {
        if (stompClient == null) {
            stompClient = Stomp.over(Stomp.ConnectionProvider.OKHTTP, WS_URL);
        }
    }

    @SuppressLint("CheckResult")
    public void connect(String token) {
        if (stompClient == null) return;
        if (stompClient.isConnected()) return;

        this.currentToken = token;
        List<StompHeader> headers = new ArrayList<>();
        headers.add(new StompHeader("Authorization", "Bearer " + token));

        Disposable lifecycleDisposable = stompClient.lifecycle()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(lifecycleEvent -> {
                    switch (lifecycleEvent.getType()) {
                        case OPENED:
                            Log.d(TAG, "Stomp connection opened");
                            retryCount = 0;
                            isReconnecting = false;
                            subscribeToTopics();
                            break;
                        case ERROR:
                            Log.e(TAG, "Stomp connection error", lifecycleEvent.getException());
                            handleReconnection();
                            break;
                        case CLOSED:
                            Log.d(TAG, "Stomp connection closed");
                            handleReconnection();
                            break;
                    }
                }, throwable -> {
                    Log.e(TAG, "Lifecycle error", throwable);
                    handleReconnection();
                });

        compositeDisposable.add(lifecycleDisposable);
        stompClient.connect(headers);
    }

    private void handleReconnection() {
        if (isReconnecting || currentToken == null) return;
        isReconnecting = true;

        int delay = (int) Math.min(Math.pow(2, retryCount) * 1000, MAX_RETRY_DELAY);
        retryCount++;

        Log.d(TAG, "Reconnecting in " + delay + " ms");

        Disposable retryDisposable = Observable.timer(delay, TimeUnit.MILLISECONDS)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(aLong -> {
                    isReconnecting = false;
                    if (!isConnected()) {
                        connect(currentToken);
                    }
                }, throwable -> isReconnecting = false);

        compositeDisposable.add(retryDisposable);
    }

    @SuppressLint("CheckResult")
    private void subscribeToTopics() {
        if (stompClient == null || !stompClient.isConnected()) return;

        Disposable msgDisp = stompClient.topic(TOPIC_MESSAGES)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(stompMessage -> {
                    Log.d(TAG, "Message received: " + stompMessage.getPayload());
                }, throwable -> Log.e(TAG, "Error on messages topic", throwable));

        Disposable livDisp = stompClient.topic(TOPIC_LIVRAISONS)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(stompMessage -> {
                    Log.d(TAG, "Livraison update received: " + stompMessage.getPayload());
                }, throwable -> Log.e(TAG, "Error on livraisons topic", throwable));

        compositeDisposable.add(msgDisp);
        compositeDisposable.add(livDisp);
    }

    public void disconnect() {
        if (stompClient != null) {
            stompClient.disconnect();
        }
        if (compositeDisposable != null) {
            compositeDisposable.clear();
        }
        currentToken = null;
        isReconnecting = false;
        retryCount = 0;
    }

    @SuppressLint("CheckResult")
    public void sendMessage(String destination, Object payload) {
        if (!isConnected()) {
            Log.w(TAG, "WS non connecté");
            return;
        }
        String jsonPayload = gson.toJson(payload);
        Disposable sendDisp = stompClient.send(destination, jsonPayload)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(() -> Log.d(TAG, "Message sent to " + destination),
                        throwable -> Log.e(TAG, "Error sending message", throwable));

        compositeDisposable.add(sendDisp);
    }

    public boolean isConnected() {
        return stompClient != null && stompClient.isConnected();
    }
}
