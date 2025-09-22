const orderTable = document.getElementById("orderTable").getElementsByTagName("tbody")[0];

// Add customer order
document.getElementById("addOrder").addEventListener("click", () => {
    const customerName = document.getElementById("customerName").value.trim().toLowerCase();
    const productName = document.getElementById("product").value.trim().toLowerCase();
    const quantity = parseInt(document.getElementById("quantity").value, 10);

    if (!customerName || !productName || isNaN(quantity) || quantity <= 0) {
        alert("Please enter complete and valid order information.");
        return;
    }

    let existingRow = findOrderRow(customerName, productName);

    if (existingRow) {
        // Update quantity if same customer + product exists
        const currentQty = parseInt(existingRow.cells[3].textContent, 10);
        existingRow.cells[3].textContent = currentQty + quantity;
    } else {
        // Add new order row
        const rowCount = orderTable.rows.length;
        const newRow = orderTable.insertRow(rowCount);

        const cell1 = newRow.insertCell(0);
        const cell2 = newRow.insertCell(1);
        const cell3 = newRow.insertCell(2);
        const cell4 = newRow.insertCell(3);
        const cell5 = newRow.insertCell(4);

        cell1.textContent = rowCount + 1;
        cell2.textContent = customerName;
        cell3.textContent = productName;
        cell4.textContent = quantity;

        // Disable delete functionality
        cell5.textContent = "Cannot delete";
    }

    document.getElementById("customerForm").reset();
});

// Helper function to find existing order row
function findOrderRow(customerName, productName) {
    for (let row of orderTable.rows) {
        if (row.cells[1].textContent === customerName && row.cells[2].textContent === productName) {
            return row;
        }
    }
    return null;
}

// Update table indexes
function updateTableIndexes() {
    const rows = orderTable.rows;
    for (let i = 0; i < rows.length; i++) {
        rows[i].cells[0].textContent = i + 1;
    }
}
