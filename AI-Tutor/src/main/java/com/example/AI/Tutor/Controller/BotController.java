package com.example.AI.Tutor.Controller;


import com.example.AI.Tutor.Model.User;
import com.example.AI.Tutor.Service.MyUserDetailsService;
import com.example.AI.Tutor.Service.UserService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@CrossOrigin(origins = "*")
@RestController
public class BotController {


    @Autowired
    MyUserDetailsService ss;


    @Autowired
    UserService ser;

    @GetMapping("/getusers")
    public List<User> getUser(){
        return ss.getusers();
    }

    @PostMapping("/regis")
    public String res(@RequestParam String username,
                      @RequestParam String password){
        User user=new User();
        user.setUsername(username);
        user.setPassword(password);
        ser.save(user);
        return "success";
    }


    private ChatClient chatClient;
    ChatMemory chatMemory = MessageWindowChatMemory.builder().build();

    public BotController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build()
                )
                .build();
    }

    private boolean waitingForConfirmation = false;
    private int messageCounter = 0; // manual counter

    @GetMapping("/aimodel/{message}")
    public String getAnswer(@PathVariable String message) {

        // 1️⃣ If we already asked "Did you understand?" → Only Yes/No allowed
        if (waitingForConfirmation) {

            if (message.equalsIgnoreCase("yes")) {

                waitingForConfirmation = false;
                messageCounter = 0; // reset counter

                // Generate 10 MCQ questions
                ChatResponse quizResponse = chatClient
                        .prompt("Generate 10 simple MCQ questions based on this conversation: "
                                )
                        .call()
                        .chatResponse();

                String quiz = quizResponse.getResult().getOutput().getText();

                return "✔ GREAT! Here are your 10 MCQ questions:\n\n" + quiz;
            }
            else if (message.equalsIgnoreCase("no")) {

                waitingForConfirmation = false;
                messageCounter = 0; // reset counter

                return "👍 No problem! I will now explain it in an even more simple and structured way. Ask again!";
            }
            else {
                return "❗ Please reply with only 'yes' or 'no'.";
            }
        }

        // 2️⃣ Normal AI conversation handling
        ChatResponse chatResponse = chatClient
                .prompt(message)
                .call()
                .chatResponse();

        String response = chatResponse.getResult().getOutput().getText();

        // 🔥 3️⃣ Count messages
        messageCounter++;
        System.out.println("Message Count = " + messageCounter);

        // 4️⃣ When user has asked 5 questions → Ask for yes/no
        if (messageCounter == 3) {
            waitingForConfirmation = true;
            return "🤔 I have explained enough! Did you understand the concept fully? (yes/no)";
        }

        return "AI: " + response;
    }
}

