package com.example.spendwise.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spendwise.ui.theme.ExpenseRedLight
import com.example.spendwise.ui.theme.IncomeGreenLight
import com.example.spendwise.utils.InsightSeverity
import com.example.spendwise.utils.SpendInsight

@Composable
fun InsightCard(
    insight: SpendInsight,
    modifier: Modifier = Modifier
) {
    val bgColor = when (insight.severity) {
        InsightSeverity.POSITIVE -> IncomeGreenLight
        InsightSeverity.WARNING -> ExpenseRedLight
        InsightSeverity.NEUTRAL -> MaterialTheme.colorScheme.surfaceVariant
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .padding(16.dp)
            .animateContentSize()
    ) {
        Text(
            text = insight.emoji,
            fontSize = 24.sp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = insight.message,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}
