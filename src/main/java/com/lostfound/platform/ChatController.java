package com.lostfound.platform;

import com.lostfound.platform.entity.*;
import com.lostfound.platform.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/chat")
public class ChatController {

    @Autowired
    private MatchRepository matchRepository;
    
    @Autowired
    private MessageRepository messageRepository;
    
    @Autowired
    private UserRepository userRepository;

    // Show chat page for a specific match
    @GetMapping("/match/{matchId}")
    public String chat(@PathVariable Long matchId, Model model, Authentication auth) {
        User currentUser = userRepository.findByEmail(auth.getName());
        Match match = matchRepository.findById(matchId).orElse(null);
        
        if (match == null || (match.getStatus() != MatchStatus.CONFIRMED && match.getStatus() != MatchStatus.RECOVERED)) {
    return "redirect:/my-matches";
}
        
        // Check if current user is part of this match
        boolean isParticipant = currentUser.equals(match.getLostReport().getUser()) ||
                                currentUser.equals(match.getFoundReport().getUser());
        if (!isParticipant) {
            return "redirect:/my-matches";
        }
        
        // Get all messages for this match, ordered by time
        List<Message> messages = messageRepository.findByMatchOrderBySentAtAsc(match);
        
        // Mark unread messages as read
        messageRepository.markAsReadForMatch(match, currentUser.getId());
        
        // Determine the other participant
        User otherUser = match.getLostReport().getUser().equals(currentUser) ?
                         match.getFoundReport().getUser() : match.getLostReport().getUser();
        
        model.addAttribute("match", match);
        model.addAttribute("messages", messages);
        model.addAttribute("otherUser", otherUser);
        
        return "chat";
    }
    
    // Send a new message
    @PostMapping("/send")
    public String sendMessage(@RequestParam Long matchId,
                              @RequestParam String content,
                              Authentication auth) {
        User sender = userRepository.findByEmail(auth.getName());
        Match match = matchRepository.findById(matchId).orElse(null);
        
        if (match == null || (match.getStatus() != MatchStatus.CONFIRMED && match.getStatus() != MatchStatus.RECOVERED)) {
            return "redirect:/my-matches";
        }
        
        // Determine receiver (the other participant)
        User receiver = match.getLostReport().getUser().equals(sender) ?
                        match.getFoundReport().getUser() : match.getLostReport().getUser();
        
        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setMatch(match);
        message.setContent(content);
        message.setIsRead(false);
        message.setSentAt(LocalDateTime.now());
        
        messageRepository.save(message);
        
        return "redirect:/chat/match/" + matchId;
    }
}