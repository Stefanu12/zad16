package com.example.zad16;

import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    private Spinner fromCurrencySpinner;
    private Spinner toCurrencySpinner;
    private ImageView fromFlag;
    private ImageView toFlag;
    private EditText amountInput;
    private TextView resultText;

    private final String[] currencies = {"PLN", "EUR", "USD", "GBP"};

    private SharedPreferences prefs;
    private static final String PREF_FROM = "pref_from";
    private static final String PREF_TO = "pref_to";

    private static final double PLN = 1.0;
    private static final double EUR_TO_PLN = 4.30;
    private static final double USD_TO_PLN = 4.00;
    private static final double GBP_TO_PLN = 4.90;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fromCurrencySpinner = findViewById(R.id.fromCurrencySpinner);
        toCurrencySpinner = findViewById(R.id.toCurrencySpinner);
        fromFlag = findViewById(R.id.fromFlag);
        toFlag = findViewById(R.id.toFlag);
        amountInput = findViewById(R.id.amountInput);
        resultText = findViewById(R.id.resultText);

        prefs = getSharedPreferences("currency_prefs", MODE_PRIVATE);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                currencies
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        fromCurrencySpinner.setAdapter(adapter);
        toCurrencySpinner.setAdapter(adapter);

        int savedFrom = prefs.getInt(PREF_FROM, 0);
        int savedTo = prefs.getInt(PREF_TO, 0);

        fromCurrencySpinner.setSelection(savedFrom);
        toCurrencySpinner.setSelection(savedTo);

        fromCurrencySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                fromFlag.setImageResource(getFlag(position));
                convertCurrency();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        toCurrencySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                toFlag.setImageResource(getFlag(position));
                convertCurrency();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        amountInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { convertCurrency(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        fromFlag.setImageResource(getFlag(savedFrom));
        toFlag.setImageResource(getFlag(savedTo));

        convertCurrency();
    }

    private int getFlag(int position) {
        switch (position) {
            case 1: return R.drawable.flag_eur;
            case 2: return R.drawable.flag_usd;
            case 3: return R.drawable.flag_gbp;
            default: return R.drawable.flag_pln;
        }
    }

    private double getRateToPLN(String currency) {
        switch (currency) {
            case "EUR": return EUR_TO_PLN;
            case "USD": return USD_TO_PLN;
            case "GBP": return GBP_TO_PLN;
            default: return PLN;
        }
    }

    private void convertCurrency() {
        String amountStr = amountInput.getText().toString();

        if (amountStr.isEmpty()) {
            resultText.setText("");
            return;
        }

        double amount = Double.parseDouble(amountStr);
        String from = fromCurrencySpinner.getSelectedItem().toString();
        String to = toCurrencySpinner.getSelectedItem().toString();

        double fromRate = getRateToPLN(from);
        double toRate = getRateToPLN(to);

        if (from.equals(to)) {
            resultText.setText(String.format("%.2f %s", amount, to));
            saveLastSelectedCurrencies();
            return;
        }

        double amountInPLN = amount * fromRate;
        double result = amountInPLN / toRate;

        resultText.setText(String.format("%.2f %s", result, to));

        saveLastSelectedCurrencies();
    }

    private void saveLastSelectedCurrencies() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(PREF_FROM, fromCurrencySpinner.getSelectedItemPosition());
        editor.putInt(PREF_TO, toCurrencySpinner.getSelectedItemPosition());
        editor.apply();
    }
}
