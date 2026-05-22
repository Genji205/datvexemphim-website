function showTab(tab){
    document.getElementById("now").style.display = "none";
    document.getElementById("soon").style.display = "none";

    document.getElementById(tab).style.display = "flex";

    document.getElementById("tabNow").classList.remove("active");
    document.getElementById("tabSoon").classList.remove("active");

    if(tab === "now"){
        document.getElementById("tabNow").classList.add("active");
    } else {
        document.getElementById("tabSoon").classList.add("active");
    }
}