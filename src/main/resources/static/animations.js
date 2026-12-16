// ========================================
// ANIMATIONS AND INTERACTIONS
// ========================================

document.addEventListener('DOMContentLoaded', function() {
  // KoFound logo special animation
  animateKoLogo();
  
  // Fade in page on load
  fadeInPage();
  
  // Add button ripple effect
  addButtonRippleEffect();
  
  // Animate elements on scroll
  animateOnScroll();
  
  // Add subtle header animations
  animateHeaders();
  
  // Add smooth transitions to cards
  animateCards();
  
  // Form field animations
  animateFormFields();
  
  // Add border draw effect on button hover
  addBorderDrawEffect();
  
  // Add floating animations
  addFloatingAnimations();
});

// ========================================
// KOFORUND LOGO ANIMATION
// ========================================
function animateKoLogo() {
  const koElements = document.querySelectorAll('.ko-special');
  koElements.forEach((el, index) => {
    el.style.opacity = '0';
    el.style.transform = 'scale(0) rotateY(90deg)';
    setTimeout(() => {
      el.style.transition = 'all 1s cubic-bezier(0.34, 1.56, 0.64, 1)';
      el.style.opacity = '1';
      el.style.transform = 'scale(1) rotateY(0deg)';
      // Koussayn signature - special pulse
      setTimeout(() => {
        el.style.animation = 'koussaynPulse 3s ease-in-out infinite';
      }, 1000);
    }, index * 300);
  });
}

// ========================================
// FADE IN PAGE
// ========================================
function fadeInPage() {
  const body = document.body;
  body.style.animation = 'pageIn 0.6s ease-out forwards';
}

// ========================================
// BUTTON RIPPLE EFFECT
// ========================================
function addButtonRippleEffect() {
  const buttons = document.querySelectorAll('button, .btn, a.btn');
  
  buttons.forEach(button => {
    button.addEventListener('click', function(e) {
      if (this.tagName === 'A' && this.target !== '_blank') {
        return;
      }
      
      const ripple = document.createElement('span');
      const rect = this.getBoundingClientRect();
      const size = Math.max(rect.width, rect.height);
      const x = e.clientX - rect.left - size / 2;
      const y = e.clientY - rect.top - size / 2;
      
      ripple.style.width = ripple.style.height = size + 'px';
      ripple.style.left = x + 'px';
      ripple.style.top = y + 'px';
      ripple.classList.add('ripple');
      
      const existingRipple = this.querySelector('.ripple');
      if (existingRipple) {
        existingRipple.remove();
      }
      
      this.appendChild(ripple);
    });
  });
}

// ========================================
// BORDER DRAW EFFECT ON HOVER
// ========================================
function addBorderDrawEffect() {
  const buttons = document.querySelectorAll('.btn, button');
  
  buttons.forEach(button => {
    button.addEventListener('mouseenter', function() {
      if (!this.style.position) {
        this.style.position = 'relative';
      }
      
      // Create border draw effect
      this.style.animation = 'borderDraw 0.6s forwards';
    });
    
    button.addEventListener('mouseleave', function() {
      this.style.animation = 'none';
    });
  });
}

// ========================================
// FLOATING ANIMATIONS
// ========================================
function addFloatingAnimations() {
  const cards = document.querySelectorAll('.stat-card, .quick-link-card');
  
  cards.forEach((card, index) => {
    card.style.animation = `float ${3 + index * 0.5}s ease-in-out infinite`;
  });
}

// ========================================
// ANIMATE ON SCROLL
// ========================================
function animateOnScroll() {
  const observerOptions = {
    threshold: 0.1,
    rootMargin: '0px 0px -50px 0px'
  };
  
  const observer = new IntersectionObserver(function(entries) {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        entry.target.classList.add('animate-in');
        observer.unobserve(entry.target);
      }
    });
  }, observerOptions);
  
  const elementsToObserve = document.querySelectorAll(
    '.card, .stat-card, .report-card, .match-card, .quick-link-card'
  );
  
  elementsToObserve.forEach(element => {
    observer.observe(element);
  });
}

// ========================================
// ANIMATE HEADERS
// ========================================
function animateHeaders() {
  const headers = document.querySelectorAll('h1, h2, h3');
  
  headers.forEach((header, index) => {
    if (header.closest('.page-header') || header.closest('.home-hero')) {
      header.style.animation = `slideDown 0.6s ease-out ${index * 0.1}s forwards`;
      header.style.opacity = '0';
    } else if (header.closest('.features-section')) {
      header.style.animation = `fadeInScale 0.5s ease-out 0.2s forwards`;
      header.style.opacity = '0';
    }
  });
}

// ========================================
// ANIMATE CARDS
// ========================================
function animateCards() {
  const cards = document.querySelectorAll('.card, .report-card, .match-card, .quick-link-card');
  
  cards.forEach((card, index) => {
    card.style.animation = `slideUp 0.5s ease-out ${index * 0.05}s forwards`;
    card.style.opacity = '0';
  });
}

// ========================================
// FORM FIELD ANIMATIONS
// ========================================
function animateFormFields() {
  const formGroups = document.querySelectorAll('.form-group');
  
  formGroups.forEach((group, index) => {
    group.style.animation = `slideInLeft 0.4s ease-out ${index * 0.05}s forwards`;
    group.style.opacity = '0';
  });
  
  const inputs = document.querySelectorAll('input, textarea, select');
  inputs.forEach(input => {
    input.addEventListener('focus', function() {
      this.style.transform = 'scale(1.02)';
      this.style.transition = 'transform 0.2s ease';
    });
    
    input.addEventListener('blur', function() {
      this.style.transform = 'scale(1)';
    });
  });
}

// ========================================
// ANIMATE STAT CARDS ON SCROLL
// ========================================
function animateStatsOnScroll() {
  const statCards = document.querySelectorAll('.stat-card');
  
  const observer = new IntersectionObserver(function(entries) {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        entry.target.style.animation = 'popIn 0.6s cubic-bezier(0.34, 1.56, 0.64, 1) forwards';
      }
    });
  }, { threshold: 0.3 });
  
  statCards.forEach(card => observer.observe(card));
}

// ========================================
// PAGE TRANSITION EFFECT
// ========================================
window.addEventListener('load', function() {
  setTimeout(animateStatsOnScroll, 100);
});

// ========================================
// BUTTON GLOW ON HOVER
// ========================================
function addButtonGlow() {
  const primaryButtons = document.querySelectorAll('.btn-primary');
  
  primaryButtons.forEach(button => {
    button.addEventListener('mouseenter', function() {
      this.style.boxShadow = '0 0 20px rgba(37, 99, 235, 0.8), 0 0 40px rgba(6, 182, 212, 0.4)';
    });
    
    button.addEventListener('mouseleave', function() {
      this.style.boxShadow = 'none';
    });
  });
}

addButtonGlow();


// ========================================
// PARALLAX EFFECT ON SCROLL
// ========================================
window.addEventListener('scroll', function() {
  const heroSection = document.querySelector('.home-hero');
  if (heroSection) {
    const scrolled = window.pageYOffset;
    heroSection.style.transform = `translateY(${scrolled * 0.5}px)`;
  }
});

// ========================================
// PULSING BADGES
// ========================================
function animateBadges() {
  const badges = document.querySelectorAll('.badge-pending, .badge-active, .badge-matched');
  
  badges.forEach((badge, index) => {
    badge.style.animation = `pulse 2s ease-in-out ${index * 0.2}s infinite`;
  });
}

animateBadges();

// ========================================
// BOUNCING ICONS
// ========================================
function addBouncingIcons() {
  const icons = document.querySelectorAll('.icon, .empty-state-icon');
  
  icons.forEach((icon, index) => {
    icon.style.animation = `bounce 2s ease-in-out ${index * 0.1}s infinite`;
  });
}

addBouncingIcons();

// ========================================
// SMOOTH PAGE FADE TRANSITIONS
// ========================================
document.querySelectorAll('a:not([target="_blank"]):not(.ripple)').forEach(link => {
  link.addEventListener('click', function(e) {
    if (this.href && !this.href.includes('#')) {
      e.preventDefault();
      document.body.style.animation = 'fadeOut 0.3s ease-out forwards';
      setTimeout(() => {
        window.location.href = this.href;
      }, 300);
    }
  });
});

// Reset body opacity on page load
document.body.addEventListener('load', function() {
  this.style.opacity = '1';
});

// ========================================
// IMAGE MODAL FUNCTIONALITY
// ========================================
function initImageModals() {
  const modal = document.getElementById('imageModal');
  const modalImg = document.getElementById('modalImg');
  const closeBtn = document.getElementById('closeModal');
  const thumbs = document.querySelectorAll('.photo-thumb');

  if (!modal) return;

  thumbs.forEach(thumb => {
    thumb.style.cursor = 'pointer';
    thumb.addEventListener('click', () => {
      modal.style.display = 'flex';
      modalImg.src = thumb.src || thumb.dataset.fullsrc;
      document.body.style.overflow = 'hidden';
    });
  });

  closeBtn.addEventListener('click', () => {
    modal.style.display = 'none';
    document.body.style.overflow = '';
  });

  modal.addEventListener('click', (e) => {
    if (e.target === modal) {
      modal.style.display = 'none';
      document.body.style.overflow = '';
    }
  });

  // ESC key close
  document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape' && modal.style.display === 'flex') {
      modal.style.display = 'none';
      document.body.style.overflow = '';
    }
  });
}

// Init on DOM load
document.addEventListener('DOMContentLoaded', initImageModals);

// ========================================
// SCROLL REVEAL WITH FADE
// ========================================
const revealElements = document.querySelectorAll('.report-card, .match-card');
const revealObserver = new IntersectionObserver((entries) => {
  entries.forEach(entry => {
    if (entry.isIntersecting) {
      entry.target.style.animation = 'revealIn 0.8s ease-out forwards';
      revealObserver.unobserve(entry.target);
    }
  });
}, { threshold: 0.1 });

revealElements.forEach(element => revealObserver.observe(element));


