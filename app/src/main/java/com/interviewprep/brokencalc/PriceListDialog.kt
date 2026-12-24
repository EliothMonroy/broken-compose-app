package com.interviewprep.brokencalc

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

// long press M+ to open
var showPriceList by mutableStateOf(false)

@Composable
fun PriceListHost(calc: CalculatorViewModel) {
    val vm: PriceListViewModel = viewModel()
    if (showPriceList) {
        PriceListDialog(
            vm = vm,
            onInsert = { value ->
                insertConstant(calc, value)
                showPriceList = false
            },
            onClose = { showPriceList = false }
        )
    }
}

@Composable
fun PriceListDialog(vm: PriceListViewModel, onInsert: (Double) -> Unit, onClose: () -> Unit) {
    var tab by rememberSaveable { mutableStateOf("list") }

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Price list") },
        text = {
            Column {
                Row {
                    TextButton(onClick = { tab = "list" }) {
                        Text("List", color = if (tab == "list") Color(0xFFFF9800) else Color.Gray)
                    }
                    TextButton(onClick = { tab = "compare" }) {
                        Text("Compare", color = if (tab == "compare") Color(0xFFFF9800) else Color.Gray)
                    }
                }
                if (tab == "list") {
                    AddItemRow(vm)
                    ItemList(vm, Modifier.weight(1f))
                } else {
                    CompareList(vm, onInsert, Modifier.weight(1f))
                }
                Text(
                    text = "Total: $" + String.format("%.2f", vm.total()),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        },
        confirmButton = {
            TextButton(enabled = vm.total() > 0, onClick = { onInsert(vm.total()) }) {
                Text("Insert total")
            }
        },
        dismissButton = {
            TextButton(onClick = onClose) {
                Text("Close")
            }
        }
    )
}

@Composable
fun AddItemRow(vm: PriceListViewModel) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }

    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Item") },
            singleLine = true,
            modifier = Modifier.weight(3f)
        )
        OutlinedTextField(
            value = price,
            onValueChange = { price = it },
            label = { Text("Price") },
            singleLine = true,
            modifier = Modifier
                .weight(2f)
                .padding(start = 4.dp)
        )
        TextButton(onClick = {
            vm.add(name, price)
            name = ""
            price = ""
        }) {
            Text("Add")
        }
    }
}

// lazy, so it stays fast with long lists
@Composable
fun ItemList(vm: PriceListViewModel, modifier: Modifier) {
    LazyColumn(modifier = modifier) {
        items(vm.items) { item ->
            PriceRow(
                item = item,
                onQuantity = { vm.quantities[item.id] = it },
                onDelete = { vm.delete(item) }
            )
            HorizontalDivider()
        }
    }
}

@Composable
fun PriceRow(item: PriceItem, onQuantity: (Int) -> Unit, onDelete: () -> Unit) {
    // tick it off once it's in the cart. saveable so it's still there after rotating
    var ticked by rememberSaveable { mutableStateOf(false) }
    // the row keeps its own number so the buttons react right away
    var quantity by remember { mutableStateOf(0) }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = ticked, onCheckedChange = { ticked = it })
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                fontSize = 16.sp,
                maxLines = 1,
                textDecoration = if (ticked) TextDecoration.LineThrough else null
            )
            Text("$" + String.format("%.2f", item.price), fontSize = 12.sp, color = Color.Gray)
        }
        SmallButton("−") {
            if (quantity > 0) {
                quantity--
                onQuantity(quantity)
            }
        }
        Text("" + quantity, fontSize = 16.sp)
        SmallButton("+") {
            quantity++
            onQuantity(quantity)
        }
        SmallButton("✕") { onDelete() }
    }
}

// TextButton is too wide for three in a row
@Composable
fun SmallButton(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        fontSize = 18.sp,
        color = Color(0xFFFF9800),
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp)
    )
}

// every price in one place, tap one to use it on the calculator
@Composable
fun CompareList(vm: PriceListViewModel, onPick: (Double) -> Unit, modifier: Modifier) {
    var sort by rememberSaveable { mutableStateOf("A–Z") }

    var sorted = vm.items.sortedBy { it.name }
    if (sort == "Cheapest") sorted = vm.items.sortedBy { it.price }
    if (sort == "Dearest") sorted = vm.items.sortedByDescending { it.price }

    Row {
        for (option in listOf("A–Z", "Cheapest", "Dearest")) {
            FilterChip(
                selected = sort == option,
                onClick = { sort = option },
                label = { Text(option) },
                modifier = Modifier.padding(end = 6.dp)
            )
        }
    }
    LazyColumn(modifier = modifier) {
        // keys make long lists faster
        items(sorted, key = { it.name }) { item ->
            Row(modifier = Modifier
                .fillMaxWidth()
                .clickable { onPick(item.price) }
                .padding(vertical = 12.dp)) {
                Text(item.name, fontSize = 16.sp, modifier = Modifier.weight(1f))
                Text("$" + String.format("%.2f", item.price), fontSize = 16.sp)
            }
            HorizontalDivider()
        }
    }
}
