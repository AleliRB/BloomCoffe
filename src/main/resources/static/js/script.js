document.addEventListener('DOMContentLoaded', function() {
    // Variables globales
    let cart = [];
    let cartCount = 0;
    let cartTotal = 0;

    // Elementos del DOM
    const modal = document.getElementById('login-modal');
    const loginBtn = document.getElementById('login-btn');
    const closeBtn = document.getElementsByClassName('close-button')[0];
    const registerBtn = document.getElementById('register-now');
    const loginForm = document.querySelector('.login-form');

    // Validación del formulario de login
    if (loginForm) {
        loginForm.addEventListener('submit', function(event) {
            event.preventDefault();
            
            const email = document.getElementById('email').value;
            const password = document.getElementById('password').value;

            if (!email || !password) {
                alert('Por favor, completa todos los campos.');
                return;
            }

            const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            if (!emailRegex.test(email)) {
                alert('Por favor, ingresa un correo electrónico válido.');
                return;
            }

            console.log('Intentando iniciar sesión con:', { email, password });
            alert('¡Login exitoso! (Esto es solo una simulación)');
            
            closeModal();
            loginForm.reset();
        });
    }

    function addToCart(product) {
        const existingProduct = cart.find(item => item.name === product.name);
        
        if (existingProduct) {
            existingProduct.quantity += 1;
        } else {
            cart.push({ ...product, quantity: 1 });
        }
        
        cartCount++;
        updateCartCounter();
        updateCartIcon();
        showNotification(`¡${product.name} agregado al carrito!`);
    }

    function removeFromCart(productName) {
        const productIndex = cart.findIndex(item => item.name === productName);
        
        if (productIndex !== -1) {
            const product = cart[productIndex];
            cartCount -= product.quantity;
            cart.splice(productIndex, 1);
            updateCartCounter();
            updateCartDisplay();
            updateCartIcon();
            showNotification(`${productName} eliminado del carrito`);
        }
    }

    function updateQuantity(productName, newQuantity) {
        const product = cart.find(item => item.name === productName);
        
        if (product && newQuantity > 0) {
            cartCount = cartCount - product.quantity + newQuantity;
            product.quantity = newQuantity;
            updateCartCounter();
            updateCartDisplay();
        } else if (newQuantity <= 0) {
            removeFromCart(productName);
        }
    }

    function updateCartCounter() {
        const cartCountElements = document.querySelectorAll('.cart-count, .content-shopping-cart .number');
        cartCountElements.forEach(element => {
            element.textContent = `(${cartCount})`;
        });
    }

    function updateCartIcon() {
        if (cartWrapper) {
            if (cart.length > 0) {
                cartWrapper.classList.add('has-items');
            } else {
                cartWrapper.classList.remove('has-items');
            }
        }
    }

    function calculateTotal() {
        return cart.reduce((total, item) => total + (item.price * item.quantity), 0);
    }

    function updateCartDisplay() {
        if (!cartItems) return;

        if (cart.length === 0) {
            cartItems.innerHTML = `
                <div class="empty-cart">
                    <i class="fa-solid fa-basket-shopping"></i>
                    <p>Tu carrito está vacío</p>
                </div>
            `;
            
            // Actualizar totales
            document.querySelector('.subtotal').textContent = 'S/0.00';
            document.querySelector('.total').textContent = 'S/5.00';
            
            return;
        }

        let cartHTML = '';
        cart.forEach(item => {
            const itemTotal = (item.price * item.quantity).toFixed(2);
            cartHTML += `
                <div class="cart-item" data-product="${item.name}">
                    <div class="cart-item-image">
                        <img src="${item.image}" alt="${item.name}">
                    </div>
                    <div class="cart-item-details">
                        <h4>${item.name}</h4>
                        <p class="cart-item-price">S/${item.price.toFixed(2)}</p>
                    </div>
                    <div class="cart-item-controls">
                        <div class="quantity-controls">
                            <button class="quantity-btn minus-btn" data-product="${item.name}">
                                <i class="fa-solid fa-minus"></i>
                            </button>
                            <span class="quantity">${item.quantity}</span>
                            <button class="quantity-btn plus-btn" data-product="${item.name}">
                                <i class="fa-solid fa-plus"></i>
                            </button>
                        </div>
                        <div class="cart-item-total">S/${itemTotal}</div>
                        <button class="remove-item-btn" data-product="${item.name}">
                            <i class="fa-solid fa-trash"></i>
                        </button>
                    </div>
                </div>
            `;
        });

        cartItems.innerHTML = cartHTML;

        // Actualizar totales
        const subtotal = calculateTotal();
        const shipping = subtotal > 0 ? 5.00 : 0;
        const total = subtotal + shipping;

        document.querySelector('.subtotal').textContent = `S/${subtotal.toFixed(2)}`;
        document.querySelector('.shipping').textContent = `S/${shipping.toFixed(2)}`;
        document.querySelector('.total').textContent = `S/${total.toFixed(2)}`;

        // Agregar event listeners a los controles del carrito
        addCartControlListeners();
    }

    function addCartControlListeners() {
        // Botones de cantidad
        document.querySelectorAll('.plus-btn').forEach(btn => {
            btn.addEventListener('click', function() {
                const productName = this.dataset.product;
                const product = cart.find(item => item.name === productName);
                if (product) {
                    updateQuantity(productName, product.quantity + 1);
                }
            });
        });

        document.querySelectorAll('.minus-btn').forEach(btn => {
            btn.addEventListener('click', function() {
                const productName = this.dataset.product;
                const product = cart.find(item => item.name === productName);
                if (product && product.quantity > 1) {
                    updateQuantity(productName, product.quantity - 1);
                }
            });
        });

        // Botones de eliminar
        document.querySelectorAll('.remove-item-btn').forEach(btn => {
            btn.addEventListener('click', function() {
                const productName = this.dataset.product;
                removeFromCart(productName);
            });
        });
    }

    // Event listeners del carrito
    if (cartWrapper) {
        cartWrapper.addEventListener('click', function() {
            openCartModal();
        });
    }

    if (cartClose) {
        cartClose.addEventListener('click', function() {
            closeCartModal();
        });
    }

    if (cartModal) {
        cartModal.addEventListener('click', function(event) {
            if (event.target === cartModal) {
                closeCartModal();
            }
        });
    }

    // FUNCIONES DEL MODAL DE PAGO
    function openPaymentModal() {
        if (paymentModal) {
            const total = calculateTotal() + (calculateTotal() > 0 ? 5.00 : 0);
            document.querySelector('.final-total').textContent = `S/${total.toFixed(2)}`;
            
            paymentModal.style.display = 'flex';
            paymentModal.classList.add('show');
            closeCartModal();
        }
    }

    function closePaymentModal() {
        if (paymentModal) {
            paymentModal.style.display = 'none';
            paymentModal.classList.remove('show');
            document.body.style.overflow = 'auto';
        }
    }

    // Event listeners del modal de pago
    if (checkoutBtn) {
        checkoutBtn.addEventListener('click', function() {
            if (cart.length === 0) {
                showNotification('Tu carrito está vacío');
                return;
            }
            openPaymentModal();
        });
    }

    if (paymentClose) {
        paymentClose.addEventListener('click', function() {
            closePaymentModal();
        });
    }

    if (paymentModal) {
        paymentModal.addEventListener('click', function(event) {
            if (event.target === paymentModal) {
                closePaymentModal();
            }
        });
    }

    // Opciones de método de pago
    document.querySelectorAll('.payment-option').forEach(option => {
        option.addEventListener('click', function() {
            document.querySelectorAll('.payment-option').forEach(opt => opt.classList.remove('active'));
            this.classList.add('active');
        });
    });

    // Botón de procesar pago
    document.querySelector('.process-payment-btn')?.addEventListener('click', function() {
        // Simular procesamiento de pago
        showNotification('¡Pago procesado con éxito!');
        
        // Limpiar carrito
        cart = [];
        cartCount = 0;
        updateCartCounter();
        updateCartIcon();
        updateCartDisplay();
        
        closePaymentModal();
        
        setTimeout(() => {
            alert('¡Gracias por tu compra! Recibirás un email de confirmación.');
        }, 1000);
    });

    // Event listeners para agregar productos al carrito
    const addToCartButtons = document.querySelectorAll('.add-cart');
    
    addToCartButtons.forEach(button => {
        button.addEventListener('click', function(event) {
            event.stopPropagation();
            
            // Obtener información del producto
            const productCard = this.closest('.card-product');
            const productName = productCard.querySelector('h3').textContent;
            const priceText = productCard.querySelector('.price').textContent;
            const price = parseFloat(priceText.replace('S/', ''));
            const image = productCard.querySelector('img').src;
            
            const product = {
                name: productName,
                price: price,
                image: image
            };
            
            addToCart(product);
            
            // Efecto visual
            this.style.transform = 'scale(0.9)';
            this.style.backgroundColor = 'var(--primary-color)';
            
            setTimeout(() => {
                this.style.transform = 'scale(1)';
                this.style.backgroundColor = '';
            }, 200);
        });
    });

    // Función para mostrar notificaciones
    function showNotification(message, duration = 3000) {
        const notification = document.createElement('div');
        notification.style.cssText = `
            position: fixed;
            top: 20px;
            right: 20px;
            background-color: var(--primary-color);
            color: white;
            padding: 1rem 2rem;
            border-radius: 5px;
            box-shadow: 0 4px 6px rgba(0,0,0,0.1);
            z-index: 9999;
            font-size: 1.4rem;
            opacity: 0;
            transform: translateX(100%);
            transition: all 0.3s ease;
        `;
        notification.textContent = message;
        
        document.body.appendChild(notification);
        
        setTimeout(() => {
            notification.style.opacity = '1';
            notification.style.transform = 'translateX(0)';
        }, 100);
        
        setTimeout(() => {
            notification.style.opacity = '0';
            notification.style.transform = 'translateX(100%)';
            setTimeout(() => {
                if (document.body.contains(notification)) {
                    document.body.removeChild(notification);
                }
            }, 300);
        }, duration);
    }

    // Cerrar modales con Escape
    document.addEventListener('keydown', function(event) {
        if (event.key === 'Escape') {
            if (modal && modal.style.display === 'flex') {
                closeModal();
            }
            if (cartModal && cartModal.style.display === 'flex') {
                closeCartModal();
            }
            if (paymentModal && paymentModal.style.display === 'flex') {
                closePaymentModal();
            }
        }
    });

    // Navegación suave
    document.querySelectorAll('a[href^="#"]').forEach(anchor => {
        anchor.addEventListener('click', function(e) {
            e.preventDefault();
            const target = document.querySelector(this.getAttribute('href'));
            if (target) {
                target.scrollIntoView({
                    behavior: 'smooth',
                    block: 'start'
                });
            }
        });
    });

    // FUNCIONALIDAD DEL MENÚ MÓVIL CORREGIDA
    const mobileMenuButton = document.querySelector('.navbar .fa-bars');
    const menu = document.querySelector('.menu');
    
    if (mobileMenuButton && menu) {
        mobileMenuButton.addEventListener('click', function() {
            menu.classList.toggle('show');
        });
        
        // Cerrar menú al hacer click en cualquier enlace
        menu.querySelectorAll('a').forEach(link => {
            link.addEventListener('click', () => {
                menu.classList.remove('show');
            });
        });
        
        // Cerrar menú al hacer click fuera de él
        document.addEventListener('click', function(event) {
            const isClickInsideNav = mobileMenuButton.contains(event.target) || menu.contains(event.target);
            if (!isClickInsideNav && menu.classList.contains('show')) {
                menu.classList.remove('show');
            }
        });
    }

    // Animaciones de scroll
    const observerOptions = {
        threshold: 0.1,
        rootMargin: '0px 0px -50px 0px'
    };

    const observer = new IntersectionObserver(function(entries) {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.style.opacity = '1';
                entry.target.style.transform = 'translateY(0)';
            }
        });
    }, observerOptions);

    const animatedElements = document.querySelectorAll('.card-product, .card-blog, .card-feature');
    animatedElements.forEach(element => {
        element.style.opacity = '0';
        element.style.transform = 'translateY(30px)';
        element.style.transition = 'opacity 0.6s ease, transform 0.6s ease';
        observer.observe(element);
    });

    // Validación en tiempo real del formulario de contacto
    const contactForm = document.querySelector('.contact-form');
    if (contactForm) {
        contactForm.addEventListener('submit', function(event) {
            event.preventDefault();
            showNotification('¡Mensaje enviado correctamente! Te contactaremos pronto.');
            this.reset();
        });
    }

    // Validación del email en tiempo real
    const emailInput = document.getElementById('email');
    const passwordInput = document.getElementById('password');
    
    if (emailInput) {
        emailInput.addEventListener('input', function() {
            const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            if (this.value && !emailRegex.test(this.value)) {
                this.style.borderColor = '#ff6b6b';
            } else {
                this.style.borderColor = 'var(--primary-color)';
            }
        });
    }
    
    if (passwordInput) {
        passwordInput.addEventListener('input', function() {
            if (this.value.length < 6 && this.value.length > 0) {
                this.style.borderColor = '#ff6b6b';
            } else {
                this.style.borderColor = 'var(--primary-color)';
            }
        });
    }

    // Carrusel del banner
    function initCarousel() {
        const slides = document.querySelectorAll('.carousel-slide');
        const indicators = document.querySelectorAll('.indicator');
        const prevBtn = document.querySelector('.prev-btn');
        const nextBtn = document.querySelector('.next-btn');
        
        if (!slides.length) return;
        
        let currentSlide = 0;
        const totalSlides = slides.length;
        
        function showSlide(index, direction = 'next') {
            const currentActiveSlide = document.querySelector('.carousel-slide.active');
            const nextActiveSlide = slides[index];
            
            if (currentActiveSlide) {
                if (direction === 'next') {
                    currentActiveSlide.classList.add('prev');
                } else {
                    currentActiveSlide.style.left = '100%';
                }
                currentActiveSlide.classList.remove('active');
            }
            
            slides.forEach((slide, i) => {
                if (i === index) {
                    slide.classList.add('active');
                    slide.classList.remove('prev');
                    slide.style.left = '0';
                } else if (i < index) {
                    slide.classList.add('prev');
                    slide.classList.remove('active');
                    slide.style.left = '-100%';
                } else {
                    slide.classList.remove('active', 'prev');
                    slide.style.left = '100%';
                }
            });
            
            indicators.forEach(indicator => indicator.classList.remove('active'));
            indicators[index].classList.add('active');
        }
        
        function nextSlide() {
            const nextIndex = (currentSlide + 1) % totalSlides;
            showSlide(nextIndex, 'next');
            currentSlide = nextIndex;
        }
        
        function prevSlide() {
            const prevIndex = (currentSlide - 1 + totalSlides) % totalSlides;
            showSlide(prevIndex, 'prev');
            currentSlide = prevIndex;
        }
        
        if (nextBtn) nextBtn.addEventListener('click', nextSlide);
        if (prevBtn) prevBtn.addEventListener('click', prevSlide);
        
        indicators.forEach((indicator, index) => {
            indicator.addEventListener('click', () => {
                const direction = index > currentSlide ? 'next' : 'prev';
                showSlide(index, direction);
                currentSlide = index;
            });
        });
        
        let autoPlayInterval = setInterval(nextSlide, 5000);
        
        const carouselContainer = document.querySelector('.banner-carousel');
        if (carouselContainer) {
            carouselContainer.addEventListener('mouseenter', () => clearInterval(autoPlayInterval));
            carouselContainer.addEventListener('mouseleave', () => {
                autoPlayInterval = setInterval(nextSlide, 5000);
            });
        }
        
        document.addEventListener('keydown', (e) => {
            if (e.key === 'ArrowLeft') prevSlide();
            else if (e.key === 'ArrowRight') nextSlide();
        });
    }

    initCarousel();

    console.log('BloomCoffe - Script cargado correctamente! ☕');
});