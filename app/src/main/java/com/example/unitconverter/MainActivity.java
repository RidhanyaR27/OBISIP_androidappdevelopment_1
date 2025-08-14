package com.example.unitconverter;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import com.google.android.material.card.MaterialCardView;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity {

    private EditText inputValue;
    private Spinner fromUnit, toUnit, categorySpinner;
    private TextView resultText;
    private ImageButton swapBtn;

    private HashMap<String, Double> lengthMap = new HashMap<>();
    private HashMap<String, Double> weightMap = new HashMap<>();
    private HashMap<String, Double> tempMap = new HashMap<>();

    String[] categories = {"Length", "Weight", "Temperature"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputValue = findViewById(R.id.input_value);
        fromUnit = findViewById(R.id.from_unit);
        toUnit = findViewById(R.id.to_unit);
        categorySpinner = findViewById(R.id.category_spinner);
        resultText = findViewById(R.id.result_text);
        swapBtn = findViewById(R.id.swap_btn);

        // Load categories
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(catAdapter);

        // Initially load Length units
        loadLengthUnits();

        categorySpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                switch (categorySpinner.getSelectedItem().toString()) {
                    case "Length":
                        loadLengthUnits();
                        break;
                    case "Weight":
                        loadWeightUnits();
                        break;
                    case "Temperature":
                        loadTempUnits();
                        break;
                }
                convert(); // Auto-convert when category changes
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                // Do nothing
            }
        });


        // Swap button click
        swapBtn.setOnClickListener(v -> {
            int fromPos = fromUnit.getSelectedItemPosition();
            int toPos = toUnit.getSelectedItemPosition();
            fromUnit.setSelection(toPos);
            toUnit.setSelection(fromPos);
            convert();
        });

        // Live conversion
        inputValue.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { convert(); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void loadLengthUnits() {
        String[] units = {"Meters", "Centimeters", "Kilometers"};
        fromUnit.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, units));
        toUnit.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, units));
        lengthMap.put("Meters", 1.0);
        lengthMap.put("Centimeters", 0.01);
        lengthMap.put("Kilometers", 1000.0);
    }

    private void loadWeightUnits() {
        String[] units = {"Kilograms", "Grams", "Pounds"};
        fromUnit.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, units));
        toUnit.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, units));
        weightMap.put("Kilograms", 1.0);
        weightMap.put("Grams", 0.001);
        weightMap.put("Pounds", 0.453592);
    }

    private void loadTempUnits() {
        String[] units = {"Celsius", "Fahrenheit", "Kelvin"};
        fromUnit.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, units));
        toUnit.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, units));
    }

    private void convert() {
        String inputStr = inputValue.getText().toString();
        if (inputStr.isEmpty()) {
            resultText.setText("Enter a value");
            return;
        }
        double value = Double.parseDouble(inputStr);
        String from = fromUnit.getSelectedItem().toString();
        String to = toUnit.getSelectedItem().toString();

        double result = 0;

        switch (categorySpinner.getSelectedItem().toString()) {
            case "Length":
                result = value * (lengthMap.get(from) / lengthMap.get(to));
                break;
            case "Weight":
                result = value * (weightMap.get(from) / weightMap.get(to));
                break;
            case "Temperature":
                result = convertTemperature(value, from, to);
                break;
        }
        resultText.setText(String.format("%.4f %s", result, to));
    }

    private double convertTemperature(double value, String from, String to) {
        if (from.equals("Celsius")) {
            if (to.equals("Fahrenheit")) return (value * 9/5) + 32;
            if (to.equals("Kelvin")) return value + 273.15;
        } else if (from.equals("Fahrenheit")) {
            if (to.equals("Celsius")) return (value - 32) * 5/9;
            if (to.equals("Kelvin")) return (value - 32) * 5/9 + 273.15;
        } else if (from.equals("Kelvin")) {
            if (to.equals("Celsius")) return value - 273.15;
            if (to.equals("Fahrenheit")) return (value - 273.15) * 9/5 + 32;
        }
        return value;
    }
}