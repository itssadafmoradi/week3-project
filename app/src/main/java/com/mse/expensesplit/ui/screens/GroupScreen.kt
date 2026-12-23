package com.mse.expensesplit.ui.screens

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mse.expensesplit.data.Expense
import com.mse.expensesplit.data.Group
import com.mse.expensesplit.data.GroupStore
import com.mse.expensesplit.data.Member
import com.mse.expensesplit.data.SettlementCalculator
import com.mse.expensesplit.data.Transfer
import com.mse.expensesplit.ui.components.NumberInput
import com.mse.expensesplit.ui.components.PrimaryButton
import com.mse.expensesplit.ui.components.SecondaryButton
import com.mse.expensesplit.ui.components.SelectInput
import com.mse.expensesplit.ui.components.TextInput
import com.mse.expensesplit.ui.theme.Dimens
import com.mse.expensesplit.ui.theme.ExpenseSplitTheme
import java.text.NumberFormat
import java.util.Locale

/**
 * One open group: the receipt for its saved expenses, and the form that
 * adds members and expenses. Opened by tapping a group row on the home list.
 */
@Composable
fun GroupScreen(
    groupId: String
) {
    val group = GroupStore.groupById(groupId)
    var showAddExpense by rememberSaveable { mutableStateOf(false) }
    val onBack = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher?.let { dispatcher ->
        { dispatcher.onBackPressed() }
    } ?: {}

    if (group == null) {
        ReceiptScaffold(
            onBack = onBack,
            bottomBar = {}
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(Dimens.ScreenPadding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Group not found",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    } else if (showAddExpense) {
        AddExpenseScreen(
            group = group,
            onBack = { showAddExpense = false },
            onAddMember = { name -> GroupStore.addMember(groupId, name) },
            onSave = { expense ->
                GroupStore.addExpense(groupId, expense)
                showAddExpense = false
            }
        )
    } else {
        ReceiptScreen(
            group = group,
            onBack = onBack,
            onAddExpense = { showAddExpense = true }
        )
    }
}

/**
 * Receipt for one group: total, expenses, and the payments from
 * [SettlementCalculator.calculateTransfers].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReceiptScreen(
    group: Group,
    onBack: () -> Unit,
    onAddExpense: () -> Unit
) {
    val transfers = SettlementCalculator.calculateTransfers(group.members, group.expenses)
    val total = group.expenses.sumOf { it.amount }

    ReceiptScaffold(
        onBack = onBack,
        bottomBar = {
            PrimaryButton(
                text = "Add expense",
                onClick = onAddExpense,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.ScreenPadding)
                    .padding(top = Dimens.spacingSm, bottom = Dimens.spacingLg)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(Dimens.ScreenPadding)
        ) {
            SummaryCard(name = group.name, total = total)

            if (group.members.isEmpty()) {
                Spacer(Modifier.height(Dimens.spacingMd))
                Text(
                    text = "No members yet. Add them before recording an expense.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(Dimens.spacingLg))
            Text(
                text = "Expenses",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(Dimens.spacingSm))
            if (group.expenses.isEmpty()) {
                Text(
                    text = "No expenses yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(Dimens.ListItemSpacing)) {
                    group.expenses.forEach { expense ->
                        ExpenseCard(expense = expense, members = group.members)
                    }
                }
            }

            if (group.expenses.isNotEmpty()) {
                Spacer(Modifier.height(Dimens.spacingLg))
                Text(
                    text = "Who pays whom",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(Dimens.spacingXs))
                Text(
                    text = "Payments that settle all balances.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(Dimens.spacingSm))
                if (transfers.isEmpty()) {
                    Text(
                        text = "No payments to settle.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(Dimens.ListItemSpacing)) {
                        transfers.forEach { transfer ->
                            TransferCard(transfer = transfer, members = group.members)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReceiptScaffold(
    onBack: () -> Unit,
    bottomBar: @Composable () -> Unit,
    title: String = "Receipt",
    content: @Composable (androidx.compose.foundation.layout.PaddingValues) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = bottomBar,
        content = content
    )
}

@Composable
private fun SummaryCard(
    name: String,
    total: Long
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(Dimens.spacingMd)) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(Dimens.spacingXs))
            Text(
                text = "Total spent",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = formatTomans(total),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ExpenseCard(
    expense: Expense,
    members: List<Member>
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(Dimens.spacingMd)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = expense.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = Dimens.spacingSm),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatTomans(expense.amount),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
            Spacer(Modifier.height(Dimens.spacingXs))
            Text(
                text = "Paid by ${memberName(members, expense.paidById)} · ${participantLabel(expense.participantIds.size)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TransferCard(
    transfer: Transfer,
    members: List<Member>
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.spacingMd),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${memberName(members, transfer.fromId)} pays ${memberName(members, transfer.toId)}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = Dimens.spacingSm)
            )
            Text(
                text = formatTomans(transfer.amount),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
        }
    }
}

/**
 * Add Expense form. Members are added here before an expense can be saved.
 * The supplied inputs have no error parameter, so a red stroke and the
 * message are drawn around them.
 */
@Composable
private fun AddExpenseScreen(
    group: Group,
    onBack: () -> Unit,
    onAddMember: (String) -> Unit,
    onSave: (Expense) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var payerId by rememberSaveable { mutableStateOf<String?>(null) }
    var participantIds by rememberSaveable { mutableStateOf(listOf<String>()) }
    var memberName by rememberSaveable { mutableStateOf("") }

    var titleError by rememberSaveable { mutableStateOf<String?>(null) }
    var amountError by rememberSaveable { mutableStateOf<String?>(null) }
    var payerError by rememberSaveable { mutableStateOf<String?>(null) }
    var participantError by rememberSaveable { mutableStateOf<String?>(null) }
    var memberNameError by rememberSaveable { mutableStateOf<String?>(null) }

    val payer = group.members.firstOrNull { it.id == payerId }

    ReceiptScaffold(
        title = "Add expense",
        onBack = onBack,
        bottomBar = {
            PrimaryButton(
                text = "Save expense",
                onClick = {
                    val parsedAmount = amount.toLongOrNull()
                    titleError = if (title.isBlank()) "Enter an expense title." else null
                    amountError = if (parsedAmount == null || parsedAmount <= 0L) {
                        "Enter a whole amount greater than zero."
                    } else {
                        null
                    }
                    payerError = if (payer == null) "Select who paid." else null
                    participantError = if (participantIds.isEmpty()) {
                        "Select at least one participant."
                    } else {
                        null
                    }
                    if (titleError == null && amountError == null && payerError == null && participantError == null) {
                        onSave(
                            Expense(
                                title = title.trim(),
                                amount = parsedAmount!!,
                                paidById = payer!!.id,
                                participantIds = group.members.map { it.id }.filter { it in participantIds }
                            )
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.ScreenPadding)
                    .padding(top = Dimens.spacingSm, bottom = Dimens.spacingLg)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(Dimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.spacingMd)
        ) {
            Text(
                text = group.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            ErrorOutlinedField(error = titleError) {
                TextInput(
                    label = "Expense title",
                    value = title,
                    onValueChange = {
                        title = it
                        titleError = null
                    }
                )
            }
            ErrorOutlinedField(error = amountError) {
                NumberInput(
                    label = "Amount (tomans)",
                    value = amount,
                    onValueChange = {
                        amount = it
                        amountError = null
                    }
                )
            }
            ErrorOutlinedField(error = payerError) {
                SelectInput(
                    label = "Payer",
                    options = group.members.map { it.name },
                    selectedOption = payer?.name,
                    onOptionSelected = { name ->
                        payerId = group.members.firstOrNull { it.name == name }?.id
                        payerError = null
                    }
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.spacingXs)) {
                Text(
                    text = "Split among",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Split equally among selected members.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.spacingSm)) {
                group.members.forEach { member ->
                    ParticipantRow(
                        name = member.name,
                        checked = member.id in participantIds,
                        inError = participantError != null,
                        onCheckedChange = { checked ->
                            participantIds = if (checked) {
                                participantIds + member.id
                            } else {
                                participantIds - member.id
                            }
                            participantError = null
                        }
                    )
                }
                if (participantError != null) {
                    Text(
                        text = participantError!!,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSm),
                verticalAlignment = Alignment.Top
            ) {
                Box(modifier = Modifier.weight(2f)) {
                    ErrorOutlinedField(error = memberNameError) {
                        TextInput(
                            label = "Member name",
                            value = memberName,
                            onValueChange = {
                                memberName = it
                                memberNameError = null
                            }
                        )
                    }
                }
                SecondaryButton(
                    text = "Add member",
                    onClick = {
                        if (memberName.isBlank()) {
                            memberNameError = "Enter a name to add a member."
                        } else {
                            onAddMember(memberName.trim())
                            memberName = ""
                            memberNameError = null
                        }
                    }
                )
            }
        }
    }
}

/**
 * The locked inputs always draw a normal outline. On error, stroke that
 * outline in the error color and place the sentence under the field.
 */
@Composable
private fun ErrorOutlinedField(
    error: String?,
    content: @Composable () -> Unit
) {
    val errorColor = MaterialTheme.colorScheme.error
    val corner = Dimens.CornerRadius
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.spacingXs)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.FieldHeight)
        ) {
            content()
            if (error != null) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 1.dp.toPx()
                    val inset = stroke / 2f
                    drawRoundRect(
                        color = errorColor,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - stroke, size.height - stroke),
                        cornerRadius = CornerRadius(corner.toPx()),
                        style = Stroke(width = stroke)
                    )
                }
            }
        }
        if (error != null) {
            Text(
                text = error,
                style = MaterialTheme.typography.labelMedium,
                color = errorColor
            )
        }
    }
}

@Composable
private fun ParticipantRow(
    name: String,
    checked: Boolean,
    inError: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = if (inError && !checked) {
        CheckboxDefaults.colors(
            uncheckedColor = MaterialTheme.colorScheme.error,
            checkmarkColor = MaterialTheme.colorScheme.onPrimary
        )
    } else {
        CheckboxDefaults.colors(
            checkedColor = MaterialTheme.colorScheme.primary,
            uncheckedColor = MaterialTheme.colorScheme.outline,
            checkmarkColor = MaterialTheme.colorScheme.onPrimary
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSm)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = colors
        )
        Text(
            text = name,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun memberName(members: List<Member>, id: String): String {
    return members.firstOrNull { it.id == id }?.name ?: "Unknown"
}

private fun participantLabel(count: Int): String {
    return if (count == 1) "1 participant" else "$count participants"
}

private fun formatTomans(amount: Long): String {
    val formatted = NumberFormat.getNumberInstance(Locale.US).format(amount)
    return "$formatted tomans"
}

@Preview(name = "Receipt", showBackground = true)
@Composable
private fun ReceiptPreview() {
    val members = listOf(
        Member(id = "sara", name = "Sara"),
        Member(id = "ali", name = "Ali"),
        Member(id = "nima", name = "Nima")
    )
    ExpenseSplitTheme {
        ReceiptScreen(
            group = Group(
                id = "1",
                name = "Northern trip",
                members = members,
                expenses = listOf(
                    Expense(
                        title = "Taxi fare",
                        amount = 90_000L,
                        paidById = "sara",
                        participantIds = members.map { it.id }
                    ),
                    Expense(
                        title = "Lunch",
                        amount = 60_000L,
                        paidById = "ali",
                        participantIds = members.map { it.id }
                    )
                )
            ),
            onBack = {},
            onAddExpense = {}
        )
    }
}

@Preview(name = "Add expense", showBackground = true)
@Composable
private fun AddExpensePreview() {
    ExpenseSplitTheme {
        AddExpenseScreen(
            group = Group(
                id = "1",
                name = "Northern trip",
                members = listOf(
                    Member(id = "sara", name = "Sara"),
                    Member(id = "ali", name = "Ali"),
                    Member(id = "nima", name = "Nima")
                ),
                expenses = emptyList()
            ),
            onBack = {},
            onAddMember = {},
            onSave = {}
        )
    }
}

@Preview(name = "Receipt empty", showBackground = true)
@Composable
private fun ReceiptEmptyPreview() {
    ExpenseSplitTheme {
        ReceiptScreen(
            group = Group(
                id = "1",
                name = "Northern trip",
                members = emptyList(),
                expenses = emptyList()
            ),
            onBack = {},
            onAddExpense = {}
        )
    }
}

@Preview(name = "Receipt no payments", showBackground = true)
@Composable
private fun ReceiptNoDebtPreview() {
    val nima = Member(id = "nima", name = "Nima")
    ExpenseSplitTheme {
        ReceiptScreen(
            group = Group(
                id = "1",
                name = "Northern trip",
                members = listOf(
                    Member(id = "sara", name = "Sara"),
                    Member(id = "ali", name = "Ali"),
                    nima
                ),
                expenses = listOf(
                    Expense(
                        title = "Museum ticket",
                        amount = 45_000L,
                        paidById = nima.id,
                        participantIds = listOf(nima.id)
                    )
                )
            ),
            onBack = {},
            onAddExpense = {}
        )
    }
}
