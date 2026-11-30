package com.nur.tunnel.helper;

import android.content.Context;

import androidx.appcompat.app.AlertDialog;

import com.nur.tunnel.view.PayloadGenerator;

public class GeneratorHelper implements PayloadGenerator.GeneratorListener {

    private Context context;
    private GeneratorListener listener;
    private AlertDialog ab;

    public GeneratorHelper(Context context) {
        this.context = context;
    }

    @Override
    public void onGeneratePayload(String payload) {
        listener.onGenerate(payload);
        // TODO: Implement this method
    }

    @Override
    public void onGeneratorClose() {
        listener.onCancel();
        // TODO: Implement this method
    }

    public void setCancelListener(GeneratorListener GeneratorListener) {
        listener = GeneratorListener;
    }

    public void show() {
        PayloadGenerator gen = new PayloadGenerator(context);
        gen.setGeneratorListener(this);
        gen.show();
    }

    public interface GeneratorListener {
        void onCancel();

        void onGenerate(String payload);
    }
}
