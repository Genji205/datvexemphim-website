let quantity = 1;
let selectedSeats = [];

// QUANTITY
function increase(){
    if(quantity < 10){
        quantity++;
        document.getElementById("qty").value = quantity;
    }
}

function decrease(){
    if(quantity > 1){
        quantity--;
        document.getElementById("qty").value = quantity;
    }
}

// MODAL
function openSeat(){
    document.getElementById("seatModal").style.display = "flex";
    renderSeats();
}

function closeSeat(){
    document.getElementById("seatModal").style.display = "none";
}

// SEAT
function renderSeats(){
    let grid = document.getElementById("seatGrid");
    grid.innerHTML = "";

    for(let i=1;i<=50;i++){
        let btn = document.createElement("button");
        btn.innerText = i;

        if(selectedSeats.includes(i)){
            btn.classList.add("selected");
        }

        btn.onclick = () => toggleSeat(i);
        grid.appendChild(btn);
    }
}

function toggleSeat(n){
    let idx = selectedSeats.indexOf(n);

    if(idx === -1){
        if(selectedSeats.length >= quantity){
            selectedSeats.shift();
        }
        selectedSeats.push(n);
    } else {
        selectedSeats.splice(idx,1);
    }

    document.getElementById("selectedSeats").innerText = selectedSeats.join(", ");
    renderSeats();
}