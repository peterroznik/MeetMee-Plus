package com.ambitious.meetmeeplus.Service;

import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.firebase.vertexai.FirebaseVertexAI;
import com.google.firebase.vertexai.GenerativeModel;
import com.google.firebase.vertexai.java.GenerativeModelFutures;
import com.google.firebase.vertexai.type.Content;
import com.google.firebase.vertexai.type.GenerationConfig;

import java.util.Collections;

public class SpeechAIFormatter {

    public static ListenableFuture<String> formatSpeechText(String rawSpeechText) {
        try {
            GenerationConfig config = new GenerationConfig.Builder().build();

            Content systemInstruction = new Content.Builder()
                    .addText("Add correct Slovak diacritics, punctuation, and question marks.")
                    .build();

            GenerativeModel baseModel = FirebaseVertexAI.getInstance().generativeModel(
                    "gemini-1.5-flash",
                    config,
                    Collections.emptyList(),
                    null,
                    null,
                    systemInstruction
            );

            GenerativeModelFutures model = GenerativeModelFutures.from(baseModel);

            // 1. Správne vytvorenie objektu Content pre prompt
            Content promptContent = new Content.Builder()
                    .addText(rawSpeechText)
                    .build();

            // 2. Transformácia Guava ListenableFuture
            return Futures.transform(
                    model.generateContent(promptContent),
                    response -> {
                        if (response != null && response.getText() != null) {
                            return response.getText();
                        }
                        return rawSpeechText;
                    },
                    MoreExecutors.directExecutor()
            );

        } catch (Exception e) {
            return Futures.immediateFuture(rawSpeechText);
        }
    }
}
