document.addEventListener("DOMContentLoaded", () => {

    const cards = document.querySelectorAll(".time-card");
    const modal = document.getElementById("seatModal");
    const container = document.getElementById("seatContainer");
    const selectedText = document.getElementById("selectedSeats");
    const countText = document.getElementById("seatCount");
    const btn = document.getElementById("confirmBtn");
    const hidden = document.getElementById("selectedSuat");

    let selected = [];

    // CHỌN SUẤT
    cards.forEach(card => {
        card.addEventListener("click", () => {
            cards.forEach(c => c.classList.remove("active"));
            card.classList.add("active");

            hidden.value = card.getAttribute("data-id");
        });
    });

    // MỞ MODAL
    window.openModal = () => {
        if (!hidden.value) {
            alert("Vui lòng chọn suất chiếu!");
            return;
        }
        modal.style.display = "flex";
    }

    // ĐÓNG
    window.closeModal = () => {
        modal.style.display = "none";
    }

    // RENDER GHẾ
    if (container && container.childElementCount === 0) {
        for (let i = 1; i <= 50; i++) {
            const seat = document.createElement("div");
            seat.classList.add("seat");
            seat.innerText = i;

            seat.onclick = () => {
                if (seat.classList.contains("selected")) {
                    seat.classList.remove("selected");
                    selected = selected.filter(s => s !== i);
                } else {
                    seat.classList.add("selected");
                    selected.push(i);
                }

                updateUI();
            };

            container.appendChild(seat);
        }
    }

    function updateUI() {
        selectedText.innerText = selected.length
            ? selected.join(", ")
            : "Chưa chọn";

        countText.innerText = selected.length;

        btn.disabled = selected.length === 0;
    }

    // CONFIRM
    btn.addEventListener("click", () => {

        if (selected.length === 0) {
            alert("Chưa chọn ghế!");
            return;
        }

        const suat = document.getElementById("selectedSuat").value;

        // gửi lên server
        fetch("/cart/add", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                masuat: suat,
                seats: selected
            })
        })
            .then(res => res.json())
            .then(data => {

                if(data.status === "duplicate"){
                    alert("❌ Ghế " + data.seats.join(", ") + " đã được chọn!");
                    return;
                }

                alert("✅ Thêm vào giỏ thành công!");

                window.location.href = "/cart";
            })

    });

});