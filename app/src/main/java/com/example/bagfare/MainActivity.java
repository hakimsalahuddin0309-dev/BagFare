package com.example.bagfare;

import android.content.Intent;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * MainActivity for BagFare - Excess Baggage Calculator.
 * Handles toolbar navigation, input validation, baggage fee calculation,
 * sharing, and the About screen.
 */
public class MainActivity extends AppCompatActivity {

    // Free baggage allowance constants (in kg)
    private static final BigDecimal ECONOMY_ALLOWANCE = new BigDecimal("20");
    private static final BigDecimal BUSINESS_ALLOWANCE = new BigDecimal("40");

    // 8% service tax rate
    private static final BigDecimal SERVICE_TAX_RATE = new BigDecimal("0.08");

    // Toolbar and containers
    private Toolbar toolbar;
    private ScrollView scrollViewMain;
    private LinearLayout layoutCalculator;
    private View layoutAbout;

    // Calculator inputs
    private EditText etBaggageWeight;
    private EditText etExcessRate;
    private RadioGroup rgTicketClass;
    private RadioButton rbBusiness;
    private Button btnCalculate;

    // Result display views
    private TextView tvResultPrompt;
    private LinearLayout layoutResultValues;
    private TextView tvExcessWeight;
    private TextView tvExcessCharge;
    private TextView tvTotalPayable;

    // About screen views
    private TextView tvGithubUrl;
    private Button btnBackToCalculator;

    private boolean isShowingAbout = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.form_visit);

        applySystemBarInsets();
        initViews();
        setupToolbar();
        setupListeners();
        setupBackNavigation();
    }

    /**
     * Apply system bar insets so the toolbar and bottom content do not overlap
     * the status bar or navigation bar on newer Android versions.
     */
    private void applySystemBarInsets() {
        View rootLayout = findViewById(R.id.rootLayout);
        ViewCompat.setOnApplyWindowInsetsListener(rootLayout, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }

    /**
     * Initialize all UI components from form_visit.xml and layout_about.xml.
     */
    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        scrollViewMain = findViewById(R.id.scrollViewMain);
        layoutCalculator = findViewById(R.id.layoutCalculator);
        layoutAbout = findViewById(R.id.layoutAbout);

        etBaggageWeight = findViewById(R.id.etBaggageWeight);
        etExcessRate = findViewById(R.id.etExcessRate);
        rgTicketClass = findViewById(R.id.rgTicketClass);
        rbBusiness = findViewById(R.id.rbBusiness);
        btnCalculate = findViewById(R.id.btnCalculate);

        tvResultPrompt = findViewById(R.id.tvResultPrompt);
        layoutResultValues = findViewById(R.id.layoutResultValues);
        tvExcessWeight = findViewById(R.id.tvExcessWeight);
        tvExcessCharge = findViewById(R.id.tvExcessCharge);
        tvTotalPayable = findViewById(R.id.tvTotalPayable);

        tvGithubUrl = findViewById(R.id.tvGithubUrl);
        btnBackToCalculator = findViewById(R.id.btnBackToCalculator);

        // Underline the GitHub URL so it looks clickable
        tvGithubUrl.setPaintFlags(tvGithubUrl.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
    }

    /**
     * Configure the custom teal toolbar at the top of the screen.
     */
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.app_name);
        }
    }

    /**
     * Attach click listeners for buttons and links.
     */
    private void setupListeners() {
        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performCalculation();
            }
        });

        btnBackToCalculator.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCalculatorScreen();
            }
        });

        tvGithubUrl.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openGitHubRepository();
            }
        });
    }

    /**
     * Handle hardware/system back button when viewing the About screen.
     */
    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (isShowingAbout) {
                    showCalculatorScreen();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            showCalculatorScreen();
            return true;
        } else if (id == R.id.action_share) {
            shareApplication();
            return true;
        } else if (id == R.id.action_about) {
            showAboutScreen();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    /**
     * Validate user inputs, compute excess baggage fee, and display results.
     */
    private void performCalculation() {
        String weightText = etBaggageWeight.getText().toString().trim();
        String rateText = etExcessRate.getText().toString().trim();

        // Validate baggage weight
        if (weightText.isEmpty()) {
            clearPreviousResult();
            etBaggageWeight.setError(getString(R.string.error_empty_weight));
            etBaggageWeight.requestFocus();
            return;
        }

        BigDecimal baggageWeight;
        try {
            baggageWeight = new BigDecimal(weightText);
        } catch (NumberFormatException e) {
            clearPreviousResult();
            etBaggageWeight.setError(getString(R.string.error_invalid_weight));
            etBaggageWeight.requestFocus();
            return;
        }

        if (baggageWeight.compareTo(BigDecimal.ZERO) < 0) {
            clearPreviousResult();
            etBaggageWeight.setError(getString(R.string.error_negative_weight));
            etBaggageWeight.requestFocus();
            return;
        }

        // Validate excess baggage rate
        if (rateText.isEmpty()) {
            clearPreviousResult();
            etExcessRate.setError(getString(R.string.error_empty_rate));
            etExcessRate.requestFocus();
            return;
        }

        BigDecimal excessRate;
        try {
            excessRate = new BigDecimal(rateText);
        } catch (NumberFormatException e) {
            clearPreviousResult();
            etExcessRate.setError(getString(R.string.error_invalid_rate));
            etExcessRate.requestFocus();
            return;
        }

        if (excessRate.compareTo(BigDecimal.ZERO) < 0) {
            clearPreviousResult();
            etExcessRate.setError(getString(R.string.error_negative_rate));
            etExcessRate.requestFocus();
            return;
        }

        // Clear any previous validation errors
        etBaggageWeight.setError(null);
        etExcessRate.setError(null);

        // Determine selected ticket class
        boolean isBusinessClass = (rgTicketClass.getCheckedRadioButtonId() == rbBusiness.getId());

        // Calculate using BigDecimal
        CalculationResult result = calculateFee(baggageWeight, isBusinessClass, excessRate);

        // Display formatted results
        tvResultPrompt.setVisibility(View.GONE);
        layoutResultValues.setVisibility(View.VISIBLE);

        tvExcessWeight.setText(formatWeight(result.excessWeight) + " kg");
        tvExcessCharge.setText("RM " + formatCurrency(result.excessCharge));
        tvTotalPayable.setText("RM " + formatCurrency(result.totalPayable));
    }

    /**
     * Clear any previous calculation result when an invalid input is submitted.
     */
    private void clearPreviousResult() {
        layoutResultValues.setVisibility(View.GONE);
        tvResultPrompt.setVisibility(View.VISIBLE);
        tvExcessWeight.setText(R.string.default_weight_value);
        tvExcessCharge.setText(R.string.default_currency_value);
        tvTotalPayable.setText(R.string.default_currency_value);
    }

    /**
     * Calculate excess baggage weight, excess charge, and total payable with 8% service tax.
     */
    public static CalculationResult calculateFee(BigDecimal baggageWeight,
                                                 boolean isBusinessClass,
                                                 BigDecimal ratePerKg) {
        BigDecimal freeAllowance = isBusinessClass ? BUSINESS_ALLOWANCE : ECONOMY_ALLOWANCE;

        // Formula 1: Excess Weight = Baggage Weight - Free Allowance (minimum 0)
        BigDecimal excessWeight = baggageWeight.subtract(freeAllowance);
        if (excessWeight.compareTo(BigDecimal.ZERO) < 0) {
            excessWeight = BigDecimal.ZERO;
        }

        // Formula 2: Excess Charge = Excess Weight * Rate per kg
        BigDecimal excessCharge = excessWeight.multiply(ratePerKg)
                .setScale(2, RoundingMode.HALF_UP);

        // Formula 3: Total Payable = Excess Charge + (Excess Charge * 0.08)
        BigDecimal serviceTax = excessCharge.multiply(SERVICE_TAX_RATE);
        BigDecimal totalPayable = excessCharge.add(serviceTax)
                .setScale(2, RoundingMode.HALF_UP);

        return new CalculationResult(excessWeight, excessCharge, totalPayable);
    }

    /**
     * Format weight without unnecessary trailing zeros (e.g., 5.0 -> 5, 2.5 -> 2.5).
     */
    public static String formatWeight(BigDecimal weight) {
        if (weight.compareTo(BigDecimal.ZERO) == 0) {
            return "0";
        }
        return weight.stripTrailingZeros().toPlainString();
    }

    /**
     * Format currency to exactly two decimal places (e.g., 81.00).
     */
    public static String formatCurrency(BigDecimal amount) {
        return String.format(Locale.US, "%.2f", amount.setScale(2, RoundingMode.HALF_UP));
    }

    /**
     * Navigate to the About screen and show the toolbar back arrow.
     */
    private void showAboutScreen() {
        isShowingAbout = true;
        layoutCalculator.setVisibility(View.GONE);
        layoutAbout.setVisibility(View.VISIBLE);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.toolbar_about_title);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        scrollViewMain.scrollTo(0, 0);
    }

    /**
     * Return to the Calculator screen and hide the toolbar back arrow.
     */
    private void showCalculatorScreen() {
        isShowingAbout = false;
        layoutAbout.setVisibility(View.GONE);
        layoutCalculator.setVisibility(View.VISIBLE);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.app_name);
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        }
        scrollViewMain.scrollTo(0, 0);
    }

    /**
     * Open the Android Sharesheet to share the GitHub repository URL.
     */
    private void shareApplication() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name));
        shareIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.github_url));
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_chooser_title)));
    }

    /**
     * Open the GitHub repository URL in the user's web browser.
     */
    private void openGitHubRepository() {
        Intent browserIntent = new Intent(Intent.ACTION_VIEW,
                Uri.parse(getString(R.string.github_url)));
        startActivity(browserIntent);
    }

    /**
     * Simple data holder for baggage fee calculation results.
     */
    public static class CalculationResult {
        public final BigDecimal excessWeight;
        public final BigDecimal excessCharge;
        public final BigDecimal totalPayable;

        public CalculationResult(BigDecimal excessWeight,
                                 BigDecimal excessCharge,
                                 BigDecimal totalPayable) {
            this.excessWeight = excessWeight;
            this.excessCharge = excessCharge;
            this.totalPayable = totalPayable;
        }
    }
}
