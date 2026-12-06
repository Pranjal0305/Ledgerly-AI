package com.ledgerly.app

import android.os.Bundle
import android.content.Intent
import android.content.Context
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import java.text.NumberFormat
import java.util.Locale

private val Purple = Color(0xFF5146E5)
private val Ink = Color(0xFF172033)
private val Muted = Color(0xFF8992A4)
private val Bg = Color(0xFFF7F8FB)
private val Line = Color(0xFFE9EDF3)
private fun money(v: Double) = "₹" + NumberFormat.getNumberInstance(Locale("en","IN")).format(v)

data class Product(val name:String, val category:String, val sku:String, val price:Double, val stock:Int, val gst:Int, val emoji:String)
data class Customer(val name:String,val phone:String,val due:Double,val invoices:Int,val status:String)
data class Bill(val id:String,val customer:String,val amount:String,val mode:String,val status:String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { LedgerlyApp() } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LedgerlyApp() {
    var tab by remember { mutableStateOf("Dashboard") }
    var moreMenu by remember { mutableStateOf(false) }
    val tabs = listOf("Dashboard","POS","Inventory","Customers")
    Scaffold(
        containerColor = Bg,
        topBar = {
            TopAppBar(
                title = { Column { Text("ledgerly.", color=Purple, fontWeight=FontWeight.Black, fontSize=22.sp); Text("BUSINESS SUITE", color=Muted, fontSize=9.sp, letterSpacing=1.5.sp) } },
                actions = { IconButton(onClick={moreMenu=true}) { Icon(Icons.Default.MoreVert, "More") }; DropdownMenu(expanded=moreMenu,onDismissRequest={moreMenu=false}) {
                    listOf("Invoices","Reports","Tools","Settings").forEach { DropdownMenuItem(text={Text(it)},onClick={tab=it;moreMenu=false}) }
                } }
            )
        },
        bottomBar = {
            NavigationBar(containerColor=Color.White) {
                val items = listOf("Dashboard","POS","Inventory","Customers","More")
                items.forEach { item ->
                    val selected = if(item=="More") tab in listOf("Invoices","Reports","Tools","Settings") else tab==item
                    NavigationBarItem(selected=selected,onClick={ if(item=="More") moreMenu=true else tab=item },
                        icon={ Icon(when(item){"Dashboard"->Icons.Default.Dashboard;"POS"->Icons.Default.PointOfSale;"Inventory"->Icons.Default.Inventory;"Customers"->Icons.Default.People;else->Icons.Default.MoreHoriz},null) },
                        label={Text(item,fontSize=10.sp)})
                }
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            when(tab) {
                "Dashboard" -> DashboardScreen(onNavigate={tab=it})
                "POS" -> PosScreen()
                "Inventory" -> InventoryScreen()
                "Customers" -> CustomersScreen()
                "Invoices" -> InvoicesScreen()
                "Reports" -> ReportsScreen()
                "Tools" -> ToolsScreen()
                else -> SettingsScreen()
            }
        }
    }
}

@Composable fun PageHeader(kicker:String,title:String,desc:String?=null) {
    Column(Modifier.fillMaxWidth().padding(bottom=14.dp)) {
        Text(kicker.uppercase(), color=Purple, fontSize=10.sp, fontWeight=FontWeight.Bold, letterSpacing=1.sp)
        Text(title, color=Ink, fontSize=25.sp, fontWeight=FontWeight.ExtraBold)
        if(desc!=null) Text(desc,color=Muted,fontSize=12.sp)
    }
}
@Composable fun ScreenBody(content:@Composable ColumnScope.()->Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),content=content)
}
@Composable fun Panel(content:@Composable ColumnScope.()->Unit) {
    Column(Modifier.fillMaxWidth().padding(bottom=12.dp).background(Color.White,RoundedCornerShape(14.dp)).border(1.dp,Line,RoundedCornerShape(14.dp)).padding(15.dp),content=content)
}
@Composable fun Stat(label:String,value:String,change:String,icon:@Composable ()->Unit={Icon(Icons.Default.TrendingUp,null,tint=Purple)}) {
    Column(Modifier.fillMaxWidth().background(Color.White,RoundedCornerShape(13.dp)).border(1.dp,Line,RoundedCornerShape(13.dp)).padding(13.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth()) { Text(label,color=Muted,fontSize=11.sp); icon() }
        Text(value,fontSize=22.sp,fontWeight=FontWeight.ExtraBold,color=Ink)
        Text(change,color=Color(0xFF15966A),fontSize=10.sp)
    }
}
@Composable fun StatGrid() {
    Column(verticalArrangement=Arrangement.spacedBy(9.dp)) {
        Row(horizontalArrangement=Arrangement.spacedBy(9.dp)) {
            Box(Modifier.weight(1f)){Stat("Today's net sales","₹48,590","+12.8% vs yesterday")}
            Box(Modifier.weight(1f)){Stat("Invoices generated","32","+8.2% today")}
        }
        Row(horizontalArrangement=Arrangement.spacedBy(9.dp)) {
            Box(Modifier.weight(1f)){Stat("Collections today","₹39,250","+6.4% receipts")}
            Box(Modifier.weight(1f)){Stat("Outstanding Udhaar","₹1,24,800","12 customers")}
        }
    }
}
@Composable fun DashboardScreen(onNavigate:(String)->Unit) {
    ScreenBody {
        PageHeader("Saturday, 5 December 2026","Good evening, Admin 👋","Here's what's happening with your business today.")
        Button(onClick={onNavigate("POS")},colors=ButtonDefaults.buttonColors(containerColor=Purple),modifier=Modifier.fillMaxWidth()) { Icon(Icons.Default.Add,null); Spacer(Modifier.width(6.dp)); Text("Create new bill") }
        Spacer(Modifier.height(13.dp)); StatGrid()
        Panel {
            Text("Sales overview",fontWeight=FontWeight.Bold,fontSize=16.sp)
            Text("Net sales and collections over the last 7 days",color=Muted,fontSize=11.sp)
            Spacer(Modifier.height(12.dp))
            val sales=listOf(18,24,21,32,28,39,34)
            Row(Modifier.fillMaxWidth().height(110.dp),horizontalArrangement=Arrangement.SpaceEvenly,verticalAlignment=Alignment.Bottom) {
                sales.forEach { n -> Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Bottom) {
                    Box(Modifier.width(25.dp).height((n*2.2).dp).background(Purple,RoundedCornerShape(topStart=5.dp,topEnd=5.dp)))
                    Text(listOf("M","T","W","T","F","S","S")[sales.indexOf(n)],fontSize=9.sp,color=Muted)
                } }
            }
            Text("Total net sales  ₹2,18,450     Collections  ₹1,76,200",fontSize=11.sp,color=Muted)
        }
        Panel {
            Text("Stock alerts",fontWeight=FontWeight.Bold,fontSize=16.sp)
            listOf("🥛  Amul Gold Milk 500ml  ·  4 units","🫙  Fortune Sunflower Oil 1L  ·  7 units","🧂  Tata Salt 1kg  ·  9 units","🌾  Aashirvaad Atta 5kg  ·  11 units").forEach { Text(it,Modifier.padding(vertical=7.dp),fontSize=12.sp,color=Ink) }
            TextButton(onClick={onNavigate("Inventory")}) { Text("Manage inventory",color=Purple) }
        }
        Panel {
            Text("Recent invoices",fontWeight=FontWeight.Bold,fontSize=16.sp)
            listOf("INV/26-27/0048   Rahul Traders   ₹12,450   Paid","INV/26-27/0047   Aarav Stores   ₹8,200   Paid","INV/26-27/0046   Mehta General Store   ₹5,780   Udhaar","INV/26-27/0045   Shree Mart   ₹2,350   Paid").forEach { Text(it,Modifier.padding(vertical=8.dp),fontSize=11.sp,color=Ink) }
            TextButton(onClick={onNavigate("Invoices")}) { Text("View all invoices",color=Purple) }
        }
        Text("FY 2026–27  ·  All amounts in INR  ·  Asia/Kolkata",color=Muted,fontSize=10.sp)
    }
}

val initialProducts = listOf(
    Product("Amul Gold Milk 500ml","DAIRY","SKU-001",34.0,24,5,"🥛"),
    Product("Fortune Sunflower Oil 1L","GROCERY","SKU-018",145.0,7,5,"🫙"),
    Product("Tata Salt 1kg","GROCERY","SKU-032",28.0,9,0,"🧂"),
    Product("Aashirvaad Atta 5kg","GROCERY","SKU-044",285.0,11,5,"🌾"),
    Product("Maggi 2-Minute Noodles","SNACKS","SKU-051",14.0,65,12,"🍜"),
    Product("Parle-G Biscuits","SNACKS","SKU-071",10.0,90,5,"🍪")
)
@Composable fun InventoryScreen() {
    var products by remember { mutableStateOf(initialProducts) }
    var query by remember { mutableStateOf("") }
    var showAdd by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }; var price by remember { mutableStateOf("") }
    ScreenBody {
        PageHeader("Catalogue management","Inventory","Manage products, stock levels, pricing and barcode labels.")
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { Box(Modifier.weight(1f)){Stat("Total products","248","+12 this month")}; Box(Modifier.weight(1f)){Stat("Low stock","14","Needs restock")} }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(query,{query=it},modifier=Modifier.fillMaxWidth(),placeholder={Text("Search products or SKU")},singleLine=true)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End){ TextButton(onClick={showAdd=true}) { Icon(Icons.Default.Add,null);Text("Add product") } }
        products.filter { it.name.contains(query,true)||it.sku.contains(query,true) }.forEach { p ->
            Panel { Row(verticalAlignment=Alignment.CenterVertically) {
                Text(p.emoji,fontSize=24.sp); Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)){Text(p.name,fontWeight=FontWeight.Bold,fontSize=13.sp);Text("${p.category} · ${p.sku}",fontSize=10.sp,color=Muted)}
                Column(horizontalAlignment=Alignment.End){Text(money(p.price),fontWeight=FontWeight.Bold);Text("${p.stock} units",fontSize=10.sp,color=if(p.stock<10) Color(0xFFD58A2B) else Muted)}
            } }
        }
    }
    if(showAdd) AlertDialog(onDismissRequest={showAdd=false},title={Text("Add product")},text={
        Column { OutlinedTextField(name,{name=it},label={Text("Product name")}); OutlinedTextField(price,{price=it},label={Text("Sale price (INR)")}) }
    },confirmButton={TextButton(onClick={price.toDoubleOrNull()?.let { products=listOf(Product(name,"UNCATEGORIZED","NEW-${products.size+1}",it,0,0,"📦"))+products };showAdd=false;name="";price=""}){Text("Add")}},dismissButton={TextButton(onClick={showAdd=false}){Text("Cancel")}})
}

@Composable fun PosScreen() {
    var query by remember { mutableStateOf("") }
    var cart by remember { mutableStateOf(mapOf<Int,Int>()) }
    var customer by remember { mutableStateOf("") }
    var cash by remember { mutableStateOf("0") }; var upi by remember { mutableStateOf("0") }
    var posted by remember { mutableStateOf(false) }
    var heldCart by remember { mutableStateOf<Map<Int,Int>?>(null) }
    var heldCustomer by remember { mutableStateOf("") }
    val products=initialProducts
    val filtered=products.filter { it.name.contains(query,true)||it.sku.contains(query,true) }
    val subtotal=cart.entries.sumOf { (i,q)->products[i].price*q }
    val tax=cart.entries.sumOf { (i,q)->products[i].price*q*products[i].gst/100.0 }
    val total=subtotal+tax; val paid=(cash.toDoubleOrNull()?:0.0)+(upi.toDoubleOrNull()?:0.0)
    ScreenBody {
        PageHeader("Point of sale","Create a new bill","Search the catalogue and add products to the current bill.")
        OutlinedTextField(query,{query=it},modifier=Modifier.fillMaxWidth(),placeholder={Text("Search product or barcode")},singleLine=true,leadingIcon={Icon(Icons.Default.Search,null)})
        Spacer(Modifier.height(8.dp))
        Text("Quick picks · ${filtered.size} products",fontWeight=FontWeight.Bold)
        filtered.forEach { p ->
            val idx=products.indexOf(p)
            Card(onClick={cart=cart+(idx to ((cart[idx]?:0)+1));posted=false},modifier=Modifier.fillMaxWidth().padding(vertical=4.dp),colors=CardDefaults.cardColors(containerColor=Color.White)) {
                Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
                    Text(p.emoji,fontSize=25.sp); Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)){Text(p.name,fontSize=12.sp,fontWeight=FontWeight.Bold);Text("GST ${p.gst}% · ${p.stock} in stock",fontSize=10.sp,color=Muted)}
                    Text(money(p.price),fontWeight=FontWeight.Bold,color=Purple)
                    Icon(Icons.Default.Add,color=Purple,contentDescription=null)
                }
            }
        }
        Panel {
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) { Text("Current bill · Draft",fontWeight=FontWeight.Bold,fontSize=17.sp); TextButton(onClick={ if(cart.isNotEmpty()){heldCart=cart;heldCustomer=customer;cart=emptyMap();customer="";posted=false} },enabled=cart.isNotEmpty()){Text("Hold bill")} }
            if(heldCart!=null) TextButton(onClick={cart=heldCart!!;customer=heldCustomer;heldCart=null}) { Text("Resume held bill",color=Purple) }
            OutlinedTextField(customer,{customer=it},modifier=Modifier.fillMaxWidth(),label={Text("Customer mobile / name")},singleLine=true)
            if(cart.isEmpty()) Text("Your cart is empty. Add products to begin.",Modifier.padding(15.dp),color=Muted,fontSize=12.sp)
            cart.forEach { (i,q) ->
                Row(Modifier.fillMaxWidth().padding(vertical=6.dp),verticalAlignment=Alignment.CenterVertically) {
                    Text(products[i].name,Modifier.weight(1f),fontSize=11.sp)
                    TextButton(onClick={cart=if(q<=1) cart-i else cart+(i to q-1)}){Text("−")}
                    Text("$q",fontWeight=FontWeight.Bold)
                    TextButton(onClick={cart=cart+(i to q+1)}){Text("+")}
                    Text(money(products[i].price*q),fontSize=11.sp)
                }
            }
            HorizontalDivider()
            BillRow("Subtotal",money(subtotal)); BillRow("GST",money(tax)); BillRow("Payable total",money(total),true)
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(cash,{cash=it},modifier=Modifier.weight(1f),label={Text("Cash")},singleLine=true)
                OutlinedTextField(upi,{upi=it},modifier=Modifier.weight(1f),label={Text("UPI")},singleLine=true)
            }
            BillRow("Paid",money(paid)); BillRow("Balance / Udhaar",money((total-paid).coerceAtLeast(0.0)))
            Button(onClick={posted=true},enabled=cart.isNotEmpty()&&paid<=total&&(total-paid<=0||customer.isNotBlank()),modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Purple)) { Text("Review & post bill") }
            if(posted) Text("Demo checkout complete. No server transaction was saved.",color=Color(0xFF15966A),fontSize=11.sp)
            Text("GST is an illustrative estimate; verify tax calculations before production use.",fontSize=9.sp,color=Muted)
        }
    }
}
@Composable fun BillRow(label:String,value:String,bold:Boolean=false) {
    Row(Modifier.fillMaxWidth().padding(vertical=4.dp),horizontalArrangement=Arrangement.SpaceBetween) { Text(label,fontSize=12.sp,color=if(bold) Ink else Muted,fontWeight=if(bold) FontWeight.Bold else FontWeight.Normal);Text(value,fontSize=12.sp,fontWeight=if(bold) FontWeight.ExtraBold else FontWeight.Medium) }
}
val customerData = listOf(
    Customer("Rahul Traders","+91 98765 43210",28450.0,12,"Active"),
    Customer("Mehta General Store","+91 98989 11223",18200.0,8,"Active"),
    Customer("Aarav Stores","+91 98111 22334",0.0,21,"Clear"),
    Customer("Kumar Enterprises","+91 96666 11223",42800.0,5,"Overdue"),
    Customer("Shree Mart","+91 97777 55443",6350.0,14,"Active")
)
@Composable fun CustomersScreen() {
    var q by remember { mutableStateOf("") }; var selected by remember { mutableStateOf<Customer?>(null) }; var amount by remember { mutableStateOf("") }
    ScreenBody {
        PageHeader("Customer relationships","Customers","Manage customer accounts, outstanding balances and repayments.")
        StatGrid()
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(q,{q=it},modifier=Modifier.fillMaxWidth(),placeholder={Text("Search customer name or mobile")},singleLine=true)
        customerData.filter { it.name.contains(q,true)||it.phone.contains(q,true) }.forEach { c ->
            Panel {
                Text(c.name,fontWeight=FontWeight.Bold,fontSize=14.sp); Text(c.phone,color=Muted,fontSize=11.sp)
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                    Column { Text("Outstanding",fontSize=10.sp,color=Muted); Text(money(c.due),fontWeight=FontWeight.ExtraBold) }
                    Text("${c.invoices} invoices · ${c.status}",fontSize=10.sp,color=if(c.status=="Overdue") Color.Red else Purple)
                    TextButton(onClick={selected=c;amount=""}){Text("Collect")}
                }
            }
        }
    }
    selected?.let { c -> AlertDialog(onDismissRequest={selected=null},title={Text("Record repayment")},text={
        Column { Text(c.name,color=Muted); OutlinedTextField(amount,{amount=it},label={Text("Amount received (₹)")}); Text("Payment method: Cash / UPI",fontSize=11.sp) }
    },confirmButton={TextButton(onClick={selected=null}){Text("Record")}},dismissButton={TextButton(onClick={selected=null}){Text("Cancel")}}) }
}
@Composable fun InvoicesScreen() {
    var q by remember { mutableStateOf("") }; var filter by remember { mutableStateOf("All") }
    val rows=listOf(Bill("INV/26-27/0048","Rahul Traders","₹12,450.00","UPI","Paid"),Bill("INV/26-27/0047","Aarav Stores","₹8,200.00","Cash","Paid"),Bill("INV/26-27/0046","Mehta General Store","₹5,780.00","Credit","Udhaar"),Bill("INV/26-27/0045","Shree Mart","₹2,350.00","UPI + Cash","Paid"),Bill("INV/26-27/0044","Walk-in Customer","₹1,240.00","Cash","Paid"),Bill("INV/26-27/0043","Kumar Enterprises","₹9,800.00","Credit","Returned"))
    ScreenBody {
        PageHeader("Sales records","Invoices & returns","Search bills, share invoice PDFs and manage returns.")
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){Box(Modifier.weight(1f)){Stat("Total invoices","1,284","")};Box(Modifier.weight(1f)){Stat("Pending balance","₹1,24,800","")}}
        OutlinedTextField(q,{q=it},modifier=Modifier.fillMaxWidth(),placeholder={Text("Search invoice or customer")},singleLine=true)
        Row(Modifier.horizontalScroll(rememberScrollState())) { listOf("All","Paid","Udhaar","Returned").forEach { TextButton(onClick={filter=it}){Text(if(filter==it)"• $it" else it,color=if(filter==it)Purple else Muted)} } }
        rows.filter { (filter=="All"||it.status==filter) && (it.id+it.customer).contains(q,true) }.forEach { b ->
            Panel { Text(b.id,color=Purple,fontWeight=FontWeight.Bold,fontSize=12.sp);Text(b.customer,fontWeight=FontWeight.Bold);Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("${b.amount} · ${b.mode}",fontSize=11.sp,color=Muted);Text(b.status,fontSize=11.sp,color=if(b.status=="Paid")Color(0xFF15966A) else Color(0xFFD58A2B),fontWeight=FontWeight.Bold)} }
        }
    }
}
@Composable fun ReportsScreen() {
    val reports=listOf("GSTR-1 Sales Register" to "Invoice-wise outward supplies with GST breakup","HSN Tax Summary" to "Taxable value and GST grouped by HSN code","Daily Tender Register" to "Cash, UPI and card collections by business day","Udhaar Outstanding" to "Invoice-wise customer balances and repayments","Daily Sales Summary" to "Net sales, returns and invoice count by date")
    ScreenBody {
        PageHeader("Business intelligence","Reports","Download IST-dated registers and summaries for business review.")
        StatGrid()
        reports.forEach { (title,desc)->Panel { Text(title,fontWeight=FontWeight.Bold);Text(desc,color=Muted,fontSize=11.sp);TextButton(onClick={}){Icon(Icons.Default.Download,null);Text("Download CSV",color=Purple)} } }
        Text("Reports are demo previews, not GST portal filing uploads.",fontSize=10.sp,color=Muted)
    }
}

@Composable fun ToolsScreen() {
    val context = LocalContext.current
    var labelName by remember { mutableStateOf("Amul Gold Milk 500ml") }
    var barcode by remember { mutableStateOf("8901234567890") }
    var phone by remember { mutableStateOf("919876543210") }
    var due by remember { mutableStateOf("1250") }
    var info by remember { mutableStateOf("Choose a tool to get started.") }
    fun shareText(title:String, body:String) {
        val intent=Intent(Intent.ACTION_SEND).apply { type="text/plain"; putExtra(Intent.EXTRA_SUBJECT,title); putExtra(Intent.EXTRA_TEXT,body) }
        context.startActivity(Intent.createChooser(intent,title))
    }
    ScreenBody {
        PageHeader("Business utilities","Tools & add-ons","Extra workflows while keeping the original Ledgerly interface.")
        Panel {
            Text("Barcode / QR label setup",fontWeight=FontWeight.Bold,fontSize=16.sp)
            OutlinedTextField(labelName,{labelName=it},modifier=Modifier.fillMaxWidth(),label={Text("Product name")},singleLine=true)
            OutlinedTextField(barcode,{barcode=it},modifier=Modifier.fillMaxWidth(),label={Text("Barcode / SKU value")},singleLine=true)
            Text("Label preview",fontWeight=FontWeight.SemiBold)
            Box(Modifier.fillMaxWidth().background(Bg,RoundedCornerShape(8.dp)).padding(14.dp),contentAlignment=Alignment.Center) { Column(horizontalAlignment=Alignment.CenterHorizontally) { Text(labelName,fontWeight=FontWeight.Bold); Text("▌▌▌ ▌▌ ▌▌▌ ▌▌▌",fontSize=26.sp,letterSpacing=2.sp); Text(barcode,fontSize=12.sp) } }
            Button(onClick={shareText("Ledgerly product label","$labelName\nBarcode: $barcode\n\nPrint this label from the receiving app.")},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Purple)){Text("Share / print label")}
            Text("For camera-based scanning and vector barcode printing, connect the ML Kit / printer module in the next build.",fontSize=10.sp,color=Muted)
        }
        Panel {
            Text("Inventory export",fontWeight=FontWeight.Bold,fontSize=16.sp)
            Text("Share a CSV inventory snapshot with spreadsheet apps.",fontSize=11.sp,color=Muted)
            Button(onClick={shareText("Ledgerly inventory.csv","Product,Category,SKU,Price,Stock,GST\n"+initialProducts.joinToString("\n"){"${it.name},${it.category},${it.sku},${it.price},${it.stock},${it.gst}"})},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Purple)){Text("Export inventory CSV")}
        }
        Panel {
            Text("WhatsApp payment reminder",fontWeight=FontWeight.Bold,fontSize=16.sp)
            OutlinedTextField(phone,{phone=it},modifier=Modifier.fillMaxWidth(),label={Text("Mobile with country code")},singleLine=true)
            OutlinedTextField(due,{due=it},modifier=Modifier.fillMaxWidth(),label={Text("Outstanding amount (₹)")},singleLine=true)
            Button(onClick={ val msg=Uri.encode("Hello, this is a friendly reminder that ₹$due is outstanding on your Ledgerly account. Please let us know once payment is made. Thank you."); val uri=Uri.parse("https://wa.me/${phone.filter{it.isDigit()}}?text=$msg"); context.startActivity(Intent(Intent.ACTION_VIEW,uri)) },modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Purple)){Text("Open WhatsApp reminder")}
            Text("Message is prepared for your review; it is not sent automatically.",fontSize=10.sp,color=Muted)
        }
        Panel {
            Text("Backup snapshot",fontWeight=FontWeight.Bold,fontSize=16.sp)
            Text("Create a shareable JSON snapshot of the sample catalogue and customer data.",fontSize=11.sp,color=Muted)
            Button(onClick={ val json="""{"products":[${initialProducts.joinToString(",") { "{\"name\":\"${it.name}\",\"sku\":\"${it.sku}\",\"price\":${it.price},\"stock\":${it.stock}}" }}],"customers":${customerData.size}}"""; shareText("Ledgerly backup.json",json) },modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Purple)){Text("Share backup JSON")}
        }
        Panel {
            Text("Returns & credit notes",fontWeight=FontWeight.Bold,fontSize=16.sp)
            Text("Open Invoices → Returned to review a return record. Credit-note accounting is a preview only in this build.",fontSize=11.sp,color=Muted)
        }
        Text(info,fontSize=10.sp,color=Muted)
    }
}

@Composable fun SettingsScreen() {
    ScreenBody {
        PageHeader("Workspace configuration","Business settings","Manage GST registration, invoice identity and backups.")
        Panel {
            Text("Business profile",fontWeight=FontWeight.Bold,fontSize=17.sp)
            listOf("Legal business name" to "My Business Pvt. Ltd.","Trading name" to "My Business","GSTIN" to "23ABCDE1234F1Z5","Business phone" to "+91 98765 43210","State" to "Madhya Pradesh","State code" to "23","Address" to "Bhopal, Madhya Pradesh").forEach { (l,v)-> var value by remember { mutableStateOf(v) }; OutlinedTextField(value,{value=it},modifier=Modifier.fillMaxWidth().padding(top=5.dp),label={Text(l)},singleLine=true) }
        }
        Panel { Text("GST & invoice preferences",fontWeight=FontWeight.Bold); Text("Reporting timezone: Asia/Kolkata",fontSize=12.sp,color=Muted); Text("Financial year: April – March",fontSize=12.sp,color=Muted);Text("Currency: INR (₹)",fontSize=12.sp,color=Muted) }
        Panel { Text("Backup & restore",fontWeight=FontWeight.Bold);Text("Use Tools for a shareable local backup snapshot and CSV exports.",fontSize=11.sp,color=Muted);Button(onClick={},colors=ButtonDefaults.buttonColors(containerColor=Purple)){Text("Backup options in Tools")} }
    }
}
