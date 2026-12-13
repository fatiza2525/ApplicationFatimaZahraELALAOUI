package com.example.applicationfatimazahraelalaoui

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.applicationfatimazahraelalaoui.ui.theme.ApplicationFatimaZahraELALAOUITheme
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.clickable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("LIFECYCLE", "onCreate")
        enableEdgeToEdge()

        setContent {
            ApplicationFatimaZahraELALAOUITheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }

    override fun onStart() { super.onStart(); Log.d("LIFECYCLE", "onStart") }
    override fun onResume() { super.onResume(); Log.d("LIFECYCLE", "onResume") }
    override fun onPause() { super.onPause(); Log.d("LIFECYCLE", "onPause") }
    override fun onStop() { super.onStop(); Log.d("LIFECYCLE", "onStop") }
    override fun onRestart() { super.onRestart(); Log.d("LIFECYCLE", "onRestart") }
    override fun onDestroy() { super.onDestroy(); Log.d("LIFECYCLE", "onDestroy") }
}

// ---------- Modification du prix (logique) ----------
fun updatePrice(
    products: MutableList<Product>,
    name: String,
    newPrice: Double
): Boolean {
    val index = products.indexOfFirst { it.name == name }
    if (index == -1) return false          // produit inexistant
    products[index] = products[index].copy(price = newPrice)
    return true
}

// ---------- 7.2.3 : liste réactive, recherche, modification ----------
@Composable
fun ProductScreen(
    modifier: Modifier = Modifier,
    viewModel: ProductViewModel = viewModel(),
    onProductClick: (Product) -> Unit = {}
) {
    // États purement visuels : ils restent dans le composable
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Product?>(null) }

    Column(modifier = modifier.padding(16.dp)) {
        TextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nom du produit") }
        )
        TextField(
            value = price,
            onValueChange = { price = it },
            label = { Text("Prix (DH)") }
        )
        Button(onClick = {
            val p = price.toDoubleOrNull()
            if (name.isNotBlank() && p != null) {
                viewModel.addProduct(name, p)
                name = ""
                price = ""
            }
        }) {
            Text("Ajouter")
        }

        TextField(
            value = viewModel.search,
            onValueChange = viewModel::onSearchChange,
            label = { Text("Rechercher") }
        )

        Text("Nombre de produits : ${viewModel.productCount}")

        val list = viewModel.filteredProducts
        if (list.isEmpty()) {
            Text("Aucun produit trouvé")
        } else {
            LazyColumn {
                items(list) { product ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${product.name} : ${product.price} DH",
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onProductClick(product) }
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Button(onClick = { editing = product }) { Text("Modifier") }
                            Button(onClick = { viewModel.removeProduct(product) }) { Text("Supprimer") }
                        }
                    }
                }
            }
        }

        editing?.let { product ->
            var newPrice by remember(product) { mutableStateOf(product.price.toString()) }
            val parsed = newPrice.toDoubleOrNull()
            val isValid = parsed != null && parsed > 0

            AlertDialog(
                onDismissRequest = { editing = null },
                title = { Text("Modifier le produit") },
                text = {
                    Column {
                        TextField(
                            value = product.name,
                            onValueChange = {},
                            label = { Text("Nom") },
                            enabled = false
                        )
                        TextField(
                            value = newPrice,
                            onValueChange = { newPrice = it },
                            label = { Text("Prix (DH)") },
                            isError = !isValid
                        )
                        if (!isValid) Text("Prix invalide : il doit être supérieur à 0")
                    }
                },
                confirmButton = {
                    Button(
                        enabled = isValid,
                        onClick = {
                            if (parsed != null && parsed > 0) {
                                viewModel.updatePrice(product.name, parsed)
                            }
                            editing = null
                        }
                    ) { Text("Enregistrer") }
                },
                dismissButton = {
                    Button(onClick = { editing = null }) { Text("Annuler") }
                }
            )
        }
    }

}

// ---------- 7.2.1 : compteur ----------
@Composable
fun Counter(modifier: Modifier = Modifier) {
    var count by remember { mutableStateOf(0) }

    Column(modifier = modifier) {
        Text("Compteur : $count")
        Button(onClick = { count++ }) { Text("Incrémenter") }
        Button(onClick = { if (count > 0) count-- }) { Text("Décrémenter") }
        Button(onClick = { count = 0 }) { Text("Réinitialiser") }
    }
}

// ---------- 7.1.1 : ProductItem ----------
data class Product(val name: String, val price: Double)

@Composable
fun ProductItem(product: Product, onButtonClick: () -> Unit) {
    Column {
        Text(text = product.name)
        Text(text = "${product.price} DH")
        Button(onClick = onButtonClick) {
            Text("Acheter")
        }
    }
}

@Composable
fun ProductsDemo(modifier: Modifier = Modifier) {
    val products = listOf(
        Product("Pomme", 12.0),
        Product("Poire", 15.0),
        Product("Banane", 9.5)
    )
    Column(modifier = modifier) {
        products.forEach { p ->
            ProductItem(p) { Log.d("PRODUCT", "Clic sur ${p.name}") }
        }
    }
}

// ---------- Code d'origine ----------
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(text = "Hello $name!", modifier = modifier)
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ApplicationFatimaZahraELALAOUITheme {
        Greeting("Android")
    }
}
@Composable
fun CounterScreen(
    modifier: Modifier = Modifier,
    viewModel: CounterViewModel = viewModel()
) {
    Column(modifier = modifier) {
        Text("Compteur : ${viewModel.count}")
        Button(onClick = { viewModel.increment() }) { Text("Incrémenter") }
        Button(onClick = { viewModel.decrement() }) { Text("Décrémenter") }
        Button(onClick = { viewModel.reset() }) { Text("Réinitialiser") }
    }
}
@Composable
fun ProductDetail(
    product: Product,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(16.dp)) {
        Text("Détail du produit")
        Text("Nom : ${product.name}")
        Text("Prix : ${product.price} DH")
        Button(onClick = onBack) { Text("Retour") }
    }
}
@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    viewModel: ProductViewModel = viewModel()
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "products",
        modifier = modifier
    ) {
        composable("products") {
            ProductScreen(
                viewModel = viewModel,
                onProductClick = { product ->
                    navController.navigate("product/${product.name}")
                }
            )
        }
        composable("product/{name}") { backStackEntry ->
            val name = backStackEntry.arguments?.getString("name")
            val product = viewModel.filteredProducts.find { it.name == name }
            if (product != null) {
                ProductDetail(
                    product = product,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}