package com.fihad.digitaltasbeeh;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import java.util.*;

public class MainActivity extends AppCompatActivity {

    private EditText inputText;
    private Button btnAnalyze;
    private CardView inputCard, resultCard;
    private AppCompatButton btnCopy, btnShare, btnReset;
    private TextView textResult, textResultLabel;
    private LinearLayout actionButtons;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputText       = findViewById(R.id.inputText);
        btnAnalyze      = findViewById(R.id.btnAnalyze);
        inputCard       = findViewById(R.id.inputCard);
        resultCard      = findViewById(R.id.resultCard);
        btnCopy         = findViewById(R.id.btnCopy);
        btnShare        = findViewById(R.id.btnShare);
        btnReset        = findViewById(R.id.btnReset);
        textResult      = findViewById(R.id.textResult);
        textResultLabel = findViewById(R.id.textResultLabel);
        actionButtons   = findViewById(R.id.actionButtons);

        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnAnalyze.setOnClickListener(v -> {
            String text = inputText.getText().toString().trim();
            if (TextUtils.isEmpty(text)) {
                Toast.makeText(this, "Please enter some text.", Toast.LENGTH_SHORT).show();
                return;
            }
            String analysis = analyzePartsOfSpeech(text);
            textResult.setText(analysis);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        });

        btnCopy.setOnClickListener(v -> {
            String result = textResult.getText().toString();
            if (!result.isEmpty()) {
                ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("Grammar Analysis", result);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
            }
        });

        btnShare.setOnClickListener(v -> {
            String result = textResult.getText().toString();
            if (!result.isEmpty()) {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_TEXT, "Grammar Analysis:\n" + result);
                startActivity(Intent.createChooser(shareIntent, "Share analysis"));
            }
        });

        btnReset.setOnClickListener(v -> {
            inputText.setText("");
            textResult.setText("");
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        });
    }

    // Basic Parts of Speech tagging for demo purposes
    private String analyzePartsOfSpeech(String text) {
        // Very simple demo: splits words and guesses by keywords/endings (not perfect)
        String[] words = text.split("\\s+");
        Map<String, String> posMap = new LinkedHashMap<>();
        for (String word : words) {
            String clean = word.replaceAll("[^a-zA-Z]", "");
            if (clean.isEmpty()) continue;
            String pos = guessPOS(clean);
            posMap.put(word, pos);
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : posMap.entrySet()) {
            sb.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
        return sb.toString().trim();
    }

    // Heuristic guess for English (for demo - use NLP for real app)
    private String guessPOS(String word) {
        word = word.toLowerCase();
        // Pronouns
        if (Arrays.asList("i", "you", "he", "she", "it", "we", "they", "me", "him", "her", "us", "them", "my", "your", "his", "their", "mine", "yours", "hers", "ours", "theirs").contains(word))
            return "Pronoun";
        // Articles
        if (Arrays.asList("a", "an", "the").contains(word))
            return "Article";
        // Prepositions
        if (Arrays.asList("in", "on", "at", "by", "with", "about", "against", "between", "into", "through", "during", "before", "after", "above", "below", "to", "from", "up", "down", "over", "under", "again", "further", "then", "once").contains(word))
            return "Preposition";
        // Conjunctions
        if (Arrays.asList("and", "but", "or", "nor", "for", "yet", "so", "although", "because", "since", "unless").contains(word))
            return "Conjunction";
        // Interjections
        if (Arrays.asList("oh", "wow", "oops", "hey", "ouch", "hmm", "ah").contains(word))
            return "Interjection";
        // Verbs (simple guess: ends with "ed", "ing", "s"; common verbs)
        if (word.endsWith("ing") || word.endsWith("ed") || word.endsWith("s") ||
                Arrays.asList("be", "have", "do", "say", "get", "make", "go", "know", "take", "see", "come", "think", "look", "want", "give", "use", "find", "tell", "ask", "work", "seem", "feel", "try", "leave", "call").contains(word))
            return "Verb";
        // Adjectives (simple guess: ends with "y", "ful", "ous", "able", "ible", "al", "ic")
        if (word.endsWith("y") || word.endsWith("ful") || word.endsWith("ous") || word.endsWith("able") || word.endsWith("ible") || word.endsWith("al") || word.endsWith("ic"))
            return "Adjective";
        // Adverbs (simple guess: ends with "ly")
        if (word.endsWith("ly"))
            return "Adverb";
        // Default: Noun
        return "Noun";
    }
}