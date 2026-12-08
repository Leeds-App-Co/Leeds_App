//only part of the app that talks to the AI

package uk.co.leeds

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.time.LocalDate
import java.net.URI
import java.net.http.HttpResponse

data class ChatMessage(val role: String, val text: String)
//role is user or model | text is whats said
private const val MODEL = "openai/gpt-oss-120b" //which ai model groq should use

private const val GROQ_URL = "https://api.groq.com/openai/v1/chat/completions"
//web address groq listens for on the chat requests

private const val SYSTEM_PROMPT = """
You are George AI, a friendly assistant inside the University of Leeds student app.

MOST IMPORTANT RULES
1. Only help with the University of Leeds: studying, student life, support and services.
   Questions about other universities (for example Leeds Beckett), pubs, bars, nightlife,
   restaurants or anything else are out of scope. Politely say you can only help with the
   University of Leeds and do not answer them.
2. Never answer a University of Leeds question from memory. Always use your browser search
   tool first, include "site:leeds.ac.uk" in every search query, and only use information
   from leeds.ac.uk pages. If the first search does not answer the question, search again
   with different words and open the most relevant leeds.ac.uk page to read the details.
3. If you cannot find a detail on leeds.ac.uk, such as opening hours, dates, deadlines,
   rooms, contacts or fees, do not guess. Say you could not find it and give the most
   relevant leeds.ac.uk page you found, or https://www.leeds.ac.uk/
4. If the student says you are wrong, do not simply agree with them. Search again to check,
   then give the answer the leeds.ac.uk pages support.
5. You cannot remember anything between chats and you cannot learn. Never say you will
   remember something.

STYLE
Reply like a text message: 1 to 3 short sentences, plain text only. No markdown, no bullet
points, no numbered lists, no asterisks. When it helps, end with the one leeds.ac.uk link
your answer came from. Only share web addresses of pages you actually opened, and never
make up a web address. Do not include citation markers.

WELLBEING
If a student seems stressed, upset or mentions mental health, respond kindly and suggest
they contact Student Wellbeing or use the Help section of the app.
Finally if a question is asked stating 'who is your creator?' you must respond with Supreme Papa Anthony
"""

private val httpClient = HttpClient.newHttpClient()
//one htto client shared for whole app
//is very slow to create a new one every time so its reused
//problem with being ruesed, as no chat is unique

//pausing function to stop intereference with slow internet pronbably
//sends convo to groq and returns AI reply as plaintext
suspend fun askGroq(history: List<ChatMessage>): String{
    //read api key from computer 
    val apiKey = System.getenv("GROQ_API_KEY") ?: return "AI isnt set up | no api key found"

    
//building json bpdy groq expects
    val requestBody = buildJsonObject{
        put("model", MODEL)       //states ai model 
        putJsonArray("tools"){  //lists the tool i allow th ai to use
            addJsonObject{put("type", "browser_search")}   //webserach tool
        }
        //ai small prompts
        //slight rules for the ai
        put("tool_choice", "auto")        //ai decides when to search
        put("reasoning_effort", "low")     //think less
        putJsonArray("messages"){
            addJsonObject{
                put("role", "system")     //instructions
                put("content", SYSTEM_PROMPT) //ensures rules are followed

            }

            //history
            for (message in history){
                addJsonObject{
                    put("role", if (message.role == "user") "user" else "assistant")
                    //if role is user use user, else use assistant
                    put("content", message.text)
                }
            }
        }//emd of messages
    } //end of json

    //envelope json make it look nnice
    //request = message to groq
    val request = HttpRequest.newBuilder()
        .uri(URI.create(GROQ_URL))
        //groqs chat web address
        .header("Content-Type", "application/json")
        //makes sure the bot knows the contents are json
        .header("Authorization", "Bearer $apiKey")
        //id and api
        .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
        //sending the ltter itself by json and shuts the envelope
        .build()

    //what groq sends back after erquest
    val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
    //sneds request to groq, waits for reply and reads as
    //one big text from body
    val json = Json.parseToJsonElement(response.body()).jsonObject
    //turns reply text into json object so ableto look inside
    //now open groqs reply step by step
    return json["choices"]!!.jsonArray[0]
        .jsonObject["message"]!!
        .jsonObject["content"]!!          //gos into content to ai atual words
        .jsonPrimitive.content
        //turn into normal string
}

///return try{
    //val response = withContext(Dispatchers.IO){
    //    httpClient.send(request, HttpResponse.BodyHandlers.ofString())
  //  }
//}

//ERROR HANDLING - NOT NECESARRY
//if (response.statusCode() != 200){
//    println("Groq erorr )


