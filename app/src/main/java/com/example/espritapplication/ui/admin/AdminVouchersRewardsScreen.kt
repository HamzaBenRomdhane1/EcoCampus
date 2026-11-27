package com.example.espritapplication.ui.admin

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.espritapplication.data.model.Voucher
import com.example.espritapplication.ui.theme.*

@Composable
fun AdminVouchersRewardsScreen(
    vouchers: List<Voucher>,
    onAddVoucher: (Voucher) -> Unit,
    onUpdateVoucher: (Voucher) -> Unit,
    onDeleteVoucher: (id: String) -> Unit
) {
    val context = LocalContext.current

    var showAddVoucherDialog by remember { mutableStateOf(false) }
    var voucherToEdit by remember { mutableStateOf<Voucher?>(null) }
    var voucherToDelete by remember { mutableStateOf<Voucher?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "GESTION DES RÉCOMPENSES",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = GreenPrimary,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Bons d'achat",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Gérez les bons d'achat attribués aux étudiants du podium.",
            fontSize = 13.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { showAddVoucherDialog = true },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
            modifier = Modifier.height(44.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Ajouter un bon d'achat", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (vouchers.isEmpty()) {
                    Text(
                        text = "Aucun bon d'achat enregistré.",
                        fontSize = 13.sp,
                        color = TextMuted,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    vouchers.forEachIndexed { index, voucher ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${voucher.topBadge} · ${voucher.title}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                                Text(voucher.description, fontSize = 12.sp, color = TextSecondary)
                                Text("${voucher.amountTnd} TND", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = GreenPrimary)
                            }
                            Row {
                                IconButton(onClick = { voucherToEdit = voucher }) { Icon(Icons.Default.Edit, "Edit", tint = GreenPrimary) }
                                IconButton(onClick = { voucherToDelete = voucher }) { Icon(Icons.Default.Delete, "Delete", tint = RedBadgeText) }
                            }
                        }
                        if (index < vouchers.size - 1) HorizontalDivider(color = CardBorderColor)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Voucher Add/Edit Dialog
    if (showAddVoucherDialog || voucherToEdit != null) {
        val currentVoucher = voucherToEdit
        var title by remember { mutableStateOf(currentVoucher?.title ?: "4e place") }
        var badge by remember { mutableStateOf(currentVoucher?.topBadge ?: "TOP 4") }
        var desc by remember { mutableStateOf(currentVoucher?.description ?: "Bon d'achat partenaire") }
        var amountText by remember { mutableStateOf(currentVoucher?.amountTnd?.toString() ?: "50") }

        Dialog(onDismissRequest = { showAddVoucherDialog = false; voucherToEdit = null }) {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(if (currentVoucher != null) "Modifier bon d'achat" else "Nouveau bon d'achat", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(value = badge, onValueChange = { badge = it }, label = { Text("Badge (ex: TOP 1)") })
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Titre (ex: 1re place)") })
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                    OutlinedTextField(value = amountText, onValueChange = { amountText = it }, label = { Text("Montant en TND") })
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            val v = Voucher(
                                id = currentVoucher?.id ?: "v_${System.currentTimeMillis()}",
                                rankLabel = badge,
                                topBadge = badge,
                                title = title,
                                description = desc,
                                amountTnd = amountText.toIntOrNull() ?: 50
                            )
                            if (currentVoucher != null) onUpdateVoucher(v) else onAddVoucher(v)
                            Toast.makeText(context, "Bon d'achat enregistré !", Toast.LENGTH_SHORT).show()
                            showAddVoucherDialog = false; voucherToEdit = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Enregistrer", color = Color.White, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }

    // Delete Confirmation
    voucherToDelete?.let { item ->
        ConfirmDeleteDialog(item.title, { voucherToDelete = null }, {
            onDeleteVoucher(item.id)
            Toast.makeText(context, "Bon d'achat supprimé !", Toast.LENGTH_SHORT).show()
            voucherToDelete = null
        })
    }
}
