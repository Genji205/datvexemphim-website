let current = 0;
let track;

window.onload = function(){
    track = document.getElementById("sliderTrack");
};

function updateSlide(){
    if(track){
        track.style.transform = `translateX(-${current * 100}vw)`;
    }
}

function nextSlide(){
    current = (current + 1) % totalSlides;
    updateSlide();
}

function prevSlide(){
    current = (current - 1 + totalSlides) % totalSlides;
    updateSlide();
}

setInterval(nextSlide, 4000);

if(window.location.search.includes("success")){
    alert("🎉 Đặt vé thành công!");
}