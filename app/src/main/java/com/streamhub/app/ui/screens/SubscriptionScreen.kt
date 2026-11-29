package com.streamhub.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.streamhub.app.model.SubscriptionTier
import com.streamhub.app.model.UserSubscription

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionScreen(
    subscription: UserSubscription,
    onSelectTier: (SubscriptionTier) -> Unit,
    onCancelSubscription: () -> Unit,
    onBack: () -> Unit
) {
    val plans = remember {
        listOf(
            SubscriptionTier.DAILY,
            SubscriptionTier.WEEKLY,
            SubscriptionTier.MONTHLY,
            SubscriptionTier.YEARLY
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("باقات الاشتراك") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (subscription.isActive) "العضوية: مشترك فعّال" else "العضوية: حساب مجاني",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "الباقة الحالية: ${subscription.tier.titleAr}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        subscription.expiryDate?.let { expiry ->
                            Text(
                                text = "تاريخ الانتهاء: $expiry",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            items(plans, key = { it.name }) { plan ->
                val isSelected = subscription.isActive && subscription.tier == plan
                Card(
                    onClick = { onSelectTier(plan) },
                    modifier = Modifier.fillMaxWidth(),
                    border = if (isSelected) {
                        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        null
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = plan.titleAr, style = MaterialTheme.typography.titleSmall)
                            Text(text = plan.subtitleAr, style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        AssistChip(
                            onClick = { onSelectTier(plan) },
                            label = { Text(if (isSelected) "مفعّلة" else "تفعيل") }
                        )
                    }
                }
            }

            if (subscription.isActive) {
                item {
                    OutlinedButton(
                        onClick = onCancelSubscription,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("إلغاء الاشتراك")
                    }
                }
            }
        }
    }
}
