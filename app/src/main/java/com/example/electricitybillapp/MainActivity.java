package com.example.electricitybillapp;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spMonth;
    EditText etUnit;
    SeekBar seekRebate;

    TextView tvRebate;
    TextView tvSelectedMonth;
    TextView tvTotalCharges;
    TextView tvRebateAmount;
    TextView tvFinalCost;
    TextView tvCategory;

    Button btnCalculate;
    Button btnReset;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        spMonth = findViewById(R.id.spMonth);
        etUnit = findViewById(R.id.etUnit);
        seekRebate = findViewById(R.id.seekRebate);

        tvRebate = findViewById(R.id.tvRebate);
        tvSelectedMonth = findViewById(R.id.tvSelectedMonth);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvRebateAmount = findViewById(R.id.tvRebateAmount);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        tvCategory = findViewById(R.id.tvCategory);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnReset = findViewById(R.id.btnReset);

        String[] months = {
                "January", "February", "March", "April",
                "May", "June", "July", "August",
                "September", "October", "November", "December"
        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        months
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spMonth.setAdapter(adapter);

        seekRebate.setMax(5);
        tvRebate.setText("0%");

        seekRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser
                    ) {
                        tvRebate.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(
                            SeekBar seekBar
                    ) {
                    }

                    @Override
                    public void onStopTrackingTouch(
                            SeekBar seekBar
                    ) {
                    }
                });

        btnCalculate.setOnClickListener(v -> {

            String unitText =
                    etUnit.getText().toString().trim();

            if (unitText.isEmpty()) {

                etUnit.setError(
                        "Please enter electricity unit"
                );

                etUnit.requestFocus();
                return;
            }

            double units =
                    Double.parseDouble(unitText);

            if (units < 1 || units > 1000) {

                etUnit.setError(
                        "Unit must be between 1 and 1000"
                );

                etUnit.requestFocus();
                return;
            }

            double totalCharges = 0;

            if (units <= 200) {

                totalCharges =
                        units * 0.218;

            }
            else if (units <= 300) {

                totalCharges =
                        (200 * 0.218)
                                +
                                ((units - 200) * 0.334);

            }
            else if (units <= 600) {

                totalCharges =
                        (200 * 0.218)
                                +
                                (100 * 0.334)
                                +
                                ((units - 300) * 0.516);

            }
            else {

                totalCharges =
                        (200 * 0.218)
                                +
                                (100 * 0.334)
                                +
                                (300 * 0.516)
                                +
                                ((units - 600) * 0.546);
            }

            double rebatePercent =
                    seekRebate.getProgress();

            double rebateAmount =
                    totalCharges *
                            rebatePercent / 100;

            double finalCost =
                    totalCharges -
                            rebateAmount;

            String usageCategory;

            if (units <= 200) {

                usageCategory = "Low Usage";

                tvCategory.setTextColor(
                        Color.parseColor("#4CAF50")
                );

            }
            else if (units <= 600) {

                usageCategory = "Moderate Usage";

                tvCategory.setTextColor(
                        Color.parseColor("#FF9800")
                );

            }
            else {

                usageCategory = "High Usage";

                tvCategory.setTextColor(
                        Color.parseColor("#F44336")
                );
            }

            String selectedMonth =
                    spMonth.getSelectedItem().toString();

            tvSelectedMonth.setText(
                    "Selected Month : "
                            + selectedMonth
            );

            tvTotalCharges.setText(
                    String.format(
                            Locale.getDefault(),
                            "RM %.2f",
                            totalCharges
                    )
            );

            tvRebateAmount.setText(
                    String.format(
                            Locale.getDefault(),
                            "RM %.2f",
                            rebateAmount
                    )
            );

            tvFinalCost.setText(
                    String.format(
                            Locale.getDefault(),
                            "RM %.2f",
                            finalCost
                    )
            );

            tvCategory.setText(
                    usageCategory
            );

            hideKeyboard();

            Toast.makeText(
                    MainActivity.this,
                    "Bill calculated successfully",
                    Toast.LENGTH_SHORT
            ).show();
        });

        btnReset.setOnClickListener(v -> {

            spMonth.setSelection(0);

            etUnit.setText("");

            seekRebate.setProgress(0);

            tvRebate.setText("0%");

            tvSelectedMonth.setText(
                    "Selected Month : January"
            );

            tvTotalCharges.setText("RM 0.00");
            tvRebateAmount.setText("RM 0.00");
            tvFinalCost.setText("RM 0.00");

            tvCategory.setText(
                    "Not Calculated"
            );

            tvCategory.setTextColor(
                    Color.parseColor("#3F51B5")
            );

            Toast.makeText(
                    MainActivity.this,
                    "Reset Successful",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }

    private void hideKeyboard() {

        View view = getCurrentFocus();

        if (view != null) {

            InputMethodManager imm =
                    (InputMethodManager)
                            getSystemService(
                                    Context.INPUT_METHOD_SERVICE
                            );

            imm.hideSoftInputFromWindow(
                    view.getWindowToken(),
                    0
            );
        }
    }
}
