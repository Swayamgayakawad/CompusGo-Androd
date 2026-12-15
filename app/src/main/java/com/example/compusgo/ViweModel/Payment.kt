package com.example.compusgo.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import android.content.ActivityNotFoundException

class Payment {

    fun openUpiPayment(
        context: Context,
        amount: String
    ) {
        val uri = Uri.parse(
            "upi://pay?pa=6362493709-2@ybl" +
                    "&pn=CampusGo" +
                    "&am=$amount" +
                    "&cu=INR"
        )

        val intent = Intent(
            Intent.ACTION_VIEW,
            uri
        )

        val chooser = Intent.createChooser(
            intent,
            "Select Payment App"
        )

        try {
            context.startActivity(chooser)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(
                context,
                "No UPI payment app (Google Pay, PhonePe, Paytm, etc.) found on this device.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}