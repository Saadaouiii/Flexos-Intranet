function verifMdp(){
    const mdp = document.getElementById("motDePasse").value;
    const confirmMdp = document.getElementById("confirmMotDePasse").value;
    const errorElemnt = document.getElementById("pwdError");

    if(mdp!= confirmMdp){
        errorElemnt.innerText ="Le mot de passe ne correspondent pas.";
        errorElemnt.style.display = "block";
        return false;
    }

    const regex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&_#\-+=])[A-Za-z\d@$!%*?&_#\-+=]{8,}$/;

    if(!regex.test(mdp)){
        errorElemnt.innerText = "Le mot de passe doit contenir au moins 8 caractères, une majuscule, une minuscule, un chiffre et un caractère spécial (@$!%*?&).";
        errorElemnt.style.display = "block";
        return false;
    }
    errorElemnt.style.display = "none";
    return true;
}


document.addEventListener('DOMContentLoaded', function() {
    var calendarEl = document.getElementById('calendar');
    var calendar = new FullCalendar.Calendar(calendarEl, {
        initialView: 'dayGridMonth',
        headerToolbar: {
            left: 'prev,next today',
            center: 'title',
            right: 'dayGridMonth,timeGridWeek,timeGridDay'
        },
        events: /*[[@{/planning/api/events}]]*/ '/planning/api/events',
        height: 650
    });
    calendar.render();
});
