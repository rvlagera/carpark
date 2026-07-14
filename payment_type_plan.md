# PaymentType Feature Activation Plan

## Overview
Implement feature gating for the PaymentType functionality so it can be enabled for paying clients and disabled for non-paying clients.

## PaymentType Feature Summary
- **What it does**: Allows cashiers to select different payment methods (Cash, Card, etc.) and enter reference numbers for transactions
- **Access point**: F11 keyboard shortcut in PaymentView dialog
- **UI elements**: Menu item + PaymentType Info display field

---

## Recommended Approach: Hybrid (YAML Default + Database Override)

This approach provides:
- Default configuration via YAML (`withPaymentType: No`)
- Runtime override via database for specific terminals
- Priority: Terminal DB setting > Global DB setting > YAML default

**For non-paying clients**: Default YAML setting keeps feature disabled
**For paying clients**: Add database record to enable the feature

---

## Implementation Steps

### Step 1: Add Property to AppProperties
**File**: `cp3-pos/src/main/kotlin/dev/themobileapps/cp3/pos/config/AppProperties.kt`

Add after line 41 (after `dualCamera`):
```kotlin
var withPaymentType: Boolean = false
```

### Step 2: Update application.yml
**File**: `config/application.yml`

Add under `pos:` section:
```yaml
withPaymentType: No
```

### Step 3: Create FeatureService
**File**: `cp3-pos/src/main/kotlin/dev/themobileapps/cp3/pos/service/FeatureService.kt`

```kotlin
package dev.themobileapps.cp3.pos.service

import dev.themobileapps.cp3.core.service.SystemParameterService
import dev.themobileapps.cp3.pos.config.AppProperties
import org.springframework.stereotype.Service

@Service
class FeatureService(
    private val properties: AppProperties,
    private val systemParameterService: SystemParameterService
) {
    companion object {
        const val FEATURE_PAYMENT_TYPE = "Feature_PaymentType_Enabled"
    }

    /**
     * Check if Payment Type feature is enabled.
     * Priority: Terminal-specific DB setting > Global DB setting > YAML default
     */
    fun isPaymentTypeEnabled(): Boolean {
        // Check terminal-specific DB override
        val terminalValue = systemParameterService.getParameterValue(
            FEATURE_PAYMENT_TYPE, properties.terminal
        )
        if (terminalValue != null) {
            return parseBoolean(terminalValue)
        }

        // Check global DB override
        val globalValue = systemParameterService.getParameterValue(FEATURE_PAYMENT_TYPE, "*")
        if (globalValue != null) {
            return parseBoolean(globalValue)
        }

        // Fall back to YAML config
        return properties.withPaymentType
    }

    private fun parseBoolean(value: String): Boolean {
        return value.equals("Yes", ignoreCase = true) ||
               value.equals("true", ignoreCase = true) ||
               value == "1"
    }
}
```

### Step 4: Update PaymentController
**File**: `cp3-pos/src/main/kotlin/dev/themobileapps/cp3/pos/controller/PaymentController.kt`

Inject FeatureService and add guard at start of `btnPaymentTypeAction()` (line 523):

```kotlin
@Controller
class PaymentController(
    private val properties: AppProperties,
    private val featureService: FeatureService,  // Add this injection
    // ... other existing dependencies
) {
    // ... existing code ...

    fun btnPaymentTypeAction(view: PaymentView, parentView: ParentPosView) {
        if (!featureService.isPaymentTypeEnabled()) return  // Add this guard

        // ... existing code continues ...
    }
}
```

### Step 5: Update PaymentView - Conditionally Render UI Elements
**File**: `cp3-pos/src/main/kotlin/dev/themobileapps/cp3/pos/view/PaymentView.kt`

Add FeatureService reference and make txtPaymentTypeInfo nullable:

```kotlin
class PaymentView(view: ParentPosView) {
    // ... existing fields ...
    var txtPaymentTypeInfo: JTextField? = null  // Make nullable

    private val featureService = ApplicationContextProvider.getBean("featureService") as FeatureService
```

**Hide Menu Item** - Replace lines 131-136 and line 151:
```kotlin
// Only add Payment Type menu item if feature is enabled
if (featureService.isPaymentTypeEnabled()) {
    val mniPaymentType = JMenuItem("Payment Type")
    mniPaymentType.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F11, 0)
    mniPaymentType.addActionListener {
        controller.btnPaymentTypeAction(this@PaymentView, parentView)
    }
    mniPaymentType.multiClickThreshhold = 1000
    mnuAction.add(mniPaymentType)
}
```

**Hide Info Field** - Replace lines 209-212 and 278-279:
```kotlin
// Only add PaymentType Info field if feature is enabled
if (featureService.isPaymentTypeEnabled()) {
    val lblPaymentTypeInfo = JLabel("PaymentType Info")
    lblPaymentTypeInfo.putClientProperty(FlatClientProperties.STYLE, "font:plain -2")
    txtPaymentTypeInfo = JTextField()
    txtPaymentTypeInfo!!.isEnabled = false
    panel.add(lblPaymentTypeInfo)
    panel.add(txtPaymentTypeInfo)
}
```

### Step 6: Update PaymentController.updateDisplay()
**File**: `cp3-pos/src/main/kotlin/dev/themobileapps/cp3/pos/controller/PaymentController.kt`

Update line 179 to handle nullable txtPaymentTypeInfo:
```kotlin
fun updateDisplay(view: PaymentView, parentView: ParentPosView) {
    // ... existing code ...
    view.txtPaymentTypeInfo?.text = getPaymentTypeInfo(transaction)  // Use safe call
    // ... rest of code ...
}
```

### Step 7: Database Configuration (For Paying Clients)

Insert system parameter for clients who should have the feature:

```sql
-- Enable for specific terminal (paying client)
INSERT INTO system_parameter (key, applies_to, value, description)
VALUES ('Feature_PaymentType_Enabled', 'Hybrid 1', 'Yes', 'Enable PaymentType for Hybrid 1');

-- Or enable globally for all terminals
INSERT INTO system_parameter (key, applies_to, value, description)
VALUES ('Feature_PaymentType_Enabled', '*', 'Yes', 'Enable PaymentType globally');
```

---

## Files Summary

| File | Action | Change |
|------|--------|--------|
| `cp3-pos/.../config/AppProperties.kt` | MODIFY | Add `withPaymentType: Boolean = false` |
| `config/application.yml` | MODIFY | Add `withPaymentType: No` |
| `cp3-pos/.../service/FeatureService.kt` | CREATE | New service for feature flag logic |
| `cp3-pos/.../controller/PaymentController.kt` | MODIFY | Inject FeatureService, add guard, safe call |
| `cp3-pos/.../view/PaymentView.kt` | MODIFY | Conditionally render menu item & info field |
| Database `system_parameter` | INSERT | Records for paying clients |

---

## Verification Checklist

### Feature Disabled (Default - Non-Paying Client)
- [ ] Start app with `withPaymentType: No` in YAML, no DB record
- [ ] F11 shortcut should do nothing
- [ ] PaymentType menu item should NOT appear in Action menu
- [ ] PaymentType Info field should NOT appear in payment screen
- [ ] Transactions still work with default payment type

### Feature Enabled (Paying Client)
- [ ] Add DB record: `('Feature_PaymentType_Enabled', 'TERMINAL_CODE', 'Yes', ...)`
- [ ] OR set `withPaymentType: Yes` in YAML
- [ ] F11 shortcut opens PaymentType dialog
- [ ] Menu item visible under Action menu
- [ ] PaymentType Info field visible in payment screen
- [ ] Can select different payment types and enter reference numbers

### Per-Terminal Override
- [ ] Terminal A with DB record `Yes` - feature enabled
- [ ] Terminal B with no DB record - feature disabled (YAML default)
- [ ] Terminal C with DB record `No` - feature explicitly disabled

---

## Usage Guide

### To Enable for a New Paying Client
```sql
INSERT INTO system_parameter (key, applies_to, value, description)
VALUES ('Feature_PaymentType_Enabled', 'CLIENT_TERMINAL_CODE', 'Yes',
        'Enable PaymentType feature for [Client Name]');
```

### To Disable for a Client Who Stops Paying
```sql
UPDATE system_parameter
SET value = 'No'
WHERE key = 'Feature_PaymentType_Enabled'
AND applies_to = 'CLIENT_TERMINAL_CODE';
```

### To Enable Globally (All Clients)
```sql
INSERT INTO system_parameter (key, applies_to, value, description)
VALUES ('Feature_PaymentType_Enabled', '*', 'Yes', 'Enable PaymentType for all terminals');
```
