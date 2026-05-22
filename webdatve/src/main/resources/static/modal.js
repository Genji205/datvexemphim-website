function openLogin(){
    document.getElementById("loginModal").style.display = "flex";
}

function closeLogin(){
    document.getElementById("loginModal").style.display = "none";
}

// click ra ngoài để đóng
window.onclick = function(e){
    let modal = document.getElementById("loginModal");
    if(e.target === modal){
        closeLogin();
    }
}
function openRegister(){
    document.getElementById("registerModal").style.display = "flex";
}

function closeRegister(){
    document.getElementById("registerModal").style.display = "none";
}

function switchToLogin(){
    closeRegister();
    openLogin();
}