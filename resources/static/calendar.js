//creating the calendar

const link = new URLSearchParams(location.search).get("link");
if (link){ //makes a new calendar saying where to draw it and then object in it {}
    const calendar = new FullCalendar.Calendar(document.getElementById("calendar"), {
        initialView: "listWeek",
        headerToolbar: {left: "prev,next today", center: "title", right: "listWeek,timeGridWeek" },
        //above is more formatting for the top toolbar
        //buttons on left cenre and right for more functionality
        events: { url: "/calendar.ics?link=" + encodeURIComponent(link), format: "ics"},
        //above says where to get the lessons
        //it gets hte address, makes it safe to put inside another address and tells FullCalendar its an iCal file

        //location pushing
        eventContent: (arg) => { //FullCalendar runs through this for every lesson
            const parts =  [];   //everything we want to show gets pushed to this list
            if (arg.view.type !== "listWeek"){ //check the viewing type
                const time = document.createElement("div"); //make a new empty div to hold the time
                time.timeContent = arg.timeText;            //put time into that div
                parts.push(time);                           //add that to list
            }
            const title = document.createElement("div"); //new div for lesson name
            title.textContent = arg.event.title;   //put lesson name into ti and add to list
            parts.push(title);
            const room = document.createElement("small");//make it so room shows in smaller text
            room.textContent = arg.event.extendedProps.location || ""; //put room into it or nothing id there isnt anything
            parts.push(room); //add the room
            return {domNodes:parts}; //hand back to FullCalendar
        },

        eventSourceFailure: () => {
            document.getElementById("error").textContent = "couldn't load the link. chekc it and try again."
        }
    });
    calendar.render(); //draws the actual calendar
}



//VARIABLES NEEDED FOR NFC CHECK-IN 
// event.start
// event.end
// event.extendedProps.location