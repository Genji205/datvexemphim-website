document.addEventListener("DOMContentLoaded", () => {
    // 1. KHAI BÁO BIẾN (Gom hết vào đầu để dễ quản lý)
    const cards = document.querySelectorAll(".time-card");
    const modal = document.getElementById("seatModal");
    const container = document.getElementById("seatContainer");
    const selectedText = document.getElementById("selectedSeats");
    const countText = document.getElementById("seatCount");
    const btn = document.getElementById("confirmBtn");
    const hidden = document.getElementById("selectedSuat");

    let selected = [];

    // 2. LOGIC CHỌN SUẤT CHIẾU
    cards.forEach(card => {
        card.addEventListener("click", () => {
            if (card.classList.contains("disabled")) return;

            cards.forEach(c => c.classList.remove("active"));
            card.classList.add("active");
            hidden.value = card.getAttribute("data-id");
        });
    });

    // 3. HÀM VẼ GHẾ (Render)
    function renderSeats(occupiedSeats) {
        container.innerHTML = "";
        selected = [];
        updateUI();

        for (let i = 1; i <= 50; i++) {
            const seat = document.createElement("div");
            seat.classList.add("seat");
            seat.innerText = i;

            if (occupiedSeats.includes(i)) {
                seat.classList.add("occupied");
            } else {
                seat.onclick = () => {
                    seat.classList.toggle("selected");
                    if (seat.classList.contains("selected")) {
                        selected.push(i);
                    } else {
                        selected = selected.filter(s => s !== i);
                    }
                    updateUI();
                };
            }
            container.appendChild(seat);
        }
    }

    // 4. MỞ MODAL (Gán vào window để gọi được từ onclick ngoài HTML)
    window.openModal = () => {
        const maSuat = hidden.value;
        if (!maSuat) {
            alert("Vui lòng chọn suất chiếu!");
            return;
        }

        fetch(`/booking/get-occupied-seats?maSuat=${maSuat}`)
            .then(res => res.json())
            .then(occupiedSeats => {
                renderSeats(occupiedSeats);
                modal.style.display = "flex";
            })
            .catch(err => {
                console.error("Lỗi lấy ghế:", err);
                renderSeats([]);
                modal.style.display = "flex";
            });
    };

    // 5. ĐÓNG MODAL
    window.closeModal = () => {
        modal.style.display = "none";
    };

    // 6. CẬP NHẬT UI
    function updateUI() {
        if (selectedText) selectedText.innerText = selected.length ? selected.join(", ") : "Chưa chọn";
        if (countText) countText.innerText = selected.length;
        if (btn) btn.disabled = (selected.length === 0);
    }

    // 7. XÁC NHẬN ĐẶT VÉ
    if (btn) {
        btn.addEventListener("click", () => {
            if (selected.length === 0) return;

            const params = new URLSearchParams();
            params.append("makh", 1);
            params.append("masuat", hidden.value);
            params.append("giave", 50000);
            selected.forEach(s => params.append("ghe", s));

            fetch("/booking/dat", {
                method: "POST",
                headers: { "Content-Type": "application/x-www-form-urlencoded" },
                body: params
            })
                .then(() => {
                    window.location.href = "/cart";
                })
                .catch(err => console.error("Lỗi:", err));
        });
    }

    // Đóng khi click ra ngoài vùng modal
    window.onclick = (event) => {
        if (event.target == modal) closeModal();
    };
});