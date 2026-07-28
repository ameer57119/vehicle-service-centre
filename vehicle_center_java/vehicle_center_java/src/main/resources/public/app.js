const API = 'http://localhost:8080/api';

document.addEventListener('DOMContentLoaded', () => {
    loadCatalog();
    loadBookings();

    document.getElementById('bookingForm').addEventListener('submit', handleBooking);
    document.getElementById('searchInput').addEventListener('input', (e) => loadCatalog(e.target.value));
});

async function loadCatalog(query = '') {
    const res = await fetch(`${API}/catalog?search=${encodeURIComponent(query)}`);
    const data = await res.json();
    
    const select = document.getElementById('serviceSelect');
    const catalogList = document.getElementById('catalogList');
    
    if (!query) {
        select.innerHTML = '<option value="">-- Choose a Service --</option>';
        data.forEach(item => {
            select.innerHTML += `<option value="${item.id}">${item.title} - $${item.price}</option>`;
        });
    }

    catalogList.innerHTML = '';
    data.forEach(item => {
        catalogList.innerHTML += `
            <li class="list-group-item d-flex justify-content-between align-items-center">
                <div>
                    <strong>${item.title}</strong>
                    <br><small class="text-muted">Category: ${item.category}</small>
                </div>
                <span class="badge bg-primary rounded-pill">$${item.price}</span>
            </li>`;
    });
}

async function handleBooking(e) {
    e.preventDefault();
    const payload = {
        customerName: document.getElementById('customerName').value,
        vehicleNo: document.getElementById('vehicleNo').value,
        serviceId: document.getElementById('serviceSelect').value
    };

    const res = await fetch(`${API}/bookings`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
    });

    const result = await res.json();
    if (result.success) {
        alert('Booking created successfully!');
        document.getElementById('bookingForm').reset();
        loadBookings();
    } else {
        alert('Error: ' + result.error);
    }
}

async function loadBookings() {
    const res = await fetch(`${API}/bookings`);
    const bookings = await res.json();
    const container = document.getElementById('bookingHistory');

    if (bookings.length === 0) {
        container.innerHTML = '<p class="text-muted">No bookings found.</p>';
        return;
    }

    container.innerHTML = bookings.map(b => `
        <div class="list-group-item mb-2 rounded shadow-sm">
            <div class="d-flex w-100 justify-content-between">
                <h6 class="mb-1 fw-bold">${b.customerName} (${b.vehicleNo})</h6>
                <small class="text-muted">${b.id}</small>
            </div>
            <p class="mb-1 text-secondary">Status: <span class="badge bg-warning text-dark">${b.status}</span></p>
            <button class="btn btn-sm btn-outline-success mt-2" onclick="generateInvoice('${b.id}')">Generate Bill</button>
        </div>
    `).join('');
}

async function generateInvoice(bookingId) {
    const res = await fetch(`${API}/billing/${bookingId}`);
    const data = await res.json();

    if (data.success) {
        const bill = data.bill;
        const billSection = document.getElementById('billSection');
        const billContent = document.getElementById('billContent');

        billSection.classList.remove('d-none');
        billContent.innerHTML = `
            <h5>Invoice ID: ${bill.invoiceId}</h5>
            <p><strong>Customer:</strong> ${bill.customerName}</p>
            <p><strong>Vehicle:</strong> ${bill.vehicleNo}</p>
            <p><strong>Service:</strong> ${bill.serviceName}</p>
            <hr>
            <p>Subtotal: $${bill.subtotal}</p>
            <p>Tax (18%): $${bill.taxAmount}</p>
            <h4><strong>Total Paid: $${bill.totalAmount}</strong></h4>
        `;
    }
}
