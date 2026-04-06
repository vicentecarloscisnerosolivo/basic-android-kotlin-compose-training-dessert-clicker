package com.example.dessertclicker.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.dessertclicker.data.Datasource
import com.example.dessertclicker.model.Dessert
import com.example.dessertclicker.model.DessertUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class DessertClickViewModel : ViewModel() {
    var dessertList = Datasource.dessertList

    private val _dessertUiState: MutableStateFlow<DessertUiState> = MutableStateFlow(DessertUiState())
    val dessertUiState: StateFlow<DessertUiState> = _dessertUiState.asStateFlow()

    fun updateRevenue() {
        _dessertUiState.update { currentState ->
            val dessertSold = currentState.dessertSold.inc()
            val nextDessertIndex = determineDessertToShow(dessertSold)
            currentState.copy(
                revenue = currentState.revenue + currentState.currentDessertPrice,
                dessertSold = currentState.dessertSold.inc(),
                currentDessertIndex = nextDessertIndex,
                currentDessertPrice = dessertList[nextDessertIndex].price,
                currentDessertImageId = dessertList[nextDessertIndex].imageId
            )
        }
    }

    fun updateDessertToShow(dessert: Dessert) {
        _dessertUiState.update { dessertState ->
            dessertState.copy(
                currentDessertImageId = dessert.imageId,
                currentDessertPrice = dessert.price
            )
        }
    }

    private fun determineDessertToShow(
        dessertsSold: Int
    ): Int {
        var dessertIndex = 0
        for (index in dessertList.indices) {
            if (dessertsSold >= dessertList[index].startProductionAmount) {
                dessertIndex = index
            } else {
                // The list of desserts is sorted by startProductionAmount. As you sell more desserts,
                // you'll start producing more expensive desserts as determined by startProductionAmount
                // We know to break as soon as we see a dessert who's "startProductionAmount" is greater
                // than the amount sold.
                break
            }
        }

        return dessertIndex
    }
}