# BagFare – Excess Baggage Calculator

**BagFare** is a native Android application built for the **ICT602 Individual Assignment**. It helps air travellers calculate excess baggage charges quickly based on their checked baggage weight, ticket class, and excess baggage rate per kilogram.

## Features

- **Excess Baggage Fee Calculator**:
  - Input checked baggage weight in kilograms (`kg`), supporting decimal values.
  - Select ticket class: **Economy (20 kg)** (default) or **Business (40 kg)**.
  - Input excess baggage rate in Malaysian Ringgit (`RM`) per kg.
  - Accurate monetary calculation using `BigDecimal` with 8% service tax included.
- **Input Validation & Error Handling**:
  - Prevents empty or negative inputs for weight and rate.
  - Displays clear error messages on invalid fields and clears previous results.
- **Toolbar Actions**:
  - **Share**: Shares the project's GitHub repository URL via the Android Sharesheet.
  - **About**: Displays developer details, version, clickable GitHub link, and a back button to return to the calculator.
- **Modern Teal UI**:
  - Clean, responsive scrollable layout using Android XML Views.

## Technologies Used

- **Language**: Java
- **UI**: Android XML Layouts (Android Views)
- **Build System**: Gradle Kotlin DSL (`build.gradle.kts`)
- **Minimum SDK**: API 23 (Android 6.0 Marshmallow)
- **IDE**: Android Studio

## Calculation Formula

1. **Free Baggage Allowance**:
   - Economy = `20 kg`
   - Business = `40 kg`
2. **Excess Weight**:
   - `Excess Weight = Baggage Weight - Free Allowance` (minimum `0`)
3. **Excess Charge**:
   - `Excess Charge = Excess Weight × Rate per kg`
4. **Total Payable**:
   - `Service Tax = Excess Charge × 0.08`
   - `Total Payable = Excess Charge + Service Tax`

## How to Open in Android Studio

1. Open **Android Studio**.
2. Click **File > Open...**.
3. Browse to `C:\Users\User\AndroidStudioProjects\BagFare` and click **OK**.
4. Wait for Android Studio to finish syncing Gradle.

## How to Run the Application

1. Connect an Android device (with USB debugging enabled) or start an Android Emulator (API 23 or higher).
2. Select the `app` run configuration in the top toolbar.
3. Click the **Run** button (green play icon) or press `Shift + F10`.

## Developer Information

- **Developer Name**: `[INSERT YOUR NAME]`
- **Group**: `[INSERT YOUR GROUP]`
- **Student Number**: `[INSERT YOUR STUDENT NUMBER]`
- **Programme Code**: `[INSERT YOUR PROGRAMME CODE]`
- **GitHub Repository**: `https://github.com/YOUR_GITHUB_USERNAME/BagFare`
