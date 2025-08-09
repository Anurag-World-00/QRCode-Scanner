package com.codinghits.qrcodescanner

import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.codinghits.qrcodescanner.ui.theme.QRCodeScannerTheme
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import com.journeyapps.barcodescanner.CaptureActivity
import android.util.Patterns
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background



class MainActivity : ComponentActivity() {

    private var textResult = mutableStateOf("")

    private val barCodeLauncher = registerForActivityResult(ScanContract()){
        result->
         if(result.contents.isNullOrEmpty()){
             Toast.makeText(this@MainActivity, "Cancelled", Toast.LENGTH_SHORT).show()
         }else{
             textResult.value = result.contents
         }
    }

    private  fun showCamera(){
        val options = ScanOptions()
        options.setDesiredBarcodeFormats(ScanOptions.ALL_CODE_TYPES)
        options.setPrompt("Scan QR ")
        options.setCameraId(0)
        options.setBeepEnabled(true)
        options.setOrientationLocked(false)

        barCodeLauncher.launch(options)
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()

    ){
        isGranted->
        if(isGranted){
            showCamera()
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QRCodeScannerTheme {

                val uriHandler = LocalUriHandler.current
                Scaffold(modifier = Modifier.fillMaxSize(),
                   floatingActionButton = {
                       FloatingActionButton(onClick = {
                           checkCameraPermission(this@MainActivity)
                       } , containerColor = Color.White ) {
                           Image(
                               painter = painterResource(R.drawable.qr),
                               contentDescription = null,
                               modifier = Modifier.size(20.dp),
                               contentScale = ContentScale.Crop
                           )
                       }

                   }
                    ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize().background(Color.White)
                            .padding(innerPadding)
                            .padding(horizontal = 10.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Image(
                            painter = painterResource(R.drawable.qr),
                            contentDescription = null,
                            modifier = Modifier.size(300.dp),
                            contentScale = ContentScale.FillWidth
                        )

                        Spacer(Modifier.height(10.dp))

                        Text(textResult.value , fontSize = 18.sp , fontWeight = FontWeight.SemiBold , modifier = Modifier.clickable{
                            if( Patterns.WEB_URL.matcher(textResult.value).matches()){

                                uriHandler.openUri(textResult.value)
                            }
                        })

                    }
                }
            }
        }
    }

    private fun checkCameraPermission(context: Context) {

        if(ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED){
            showCamera()
        }else{
            requestPermissionLauncher.launch(android.Manifest.permission.CAMERA)
        }

    }
}

