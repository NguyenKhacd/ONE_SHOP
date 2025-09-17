/**
 * OneShop Main JavaScript File
 */

$(document).ready(function () {
  // Initialize tooltips
  var tooltipTriggerList = [].slice.call(
    document.querySelectorAll('[data-bs-toggle="tooltip"]')
  );
  var tooltipList = tooltipTriggerList.map(function (tooltipTriggerEl) {
    return new bootstrap.Tooltip(tooltipTriggerEl);
  });

  // Initialize popovers
  var popoverTriggerList = [].slice.call(
    document.querySelectorAll('[data-bs-toggle="popover"]')
  );
  var popoverList = popoverTriggerList.map(function (popoverTriggerEl) {
    return new bootstrap.Popover(popoverTriggerEl);
  });

  // Smooth scrolling for anchor links
  $('a[href*="#"]:not([href="#"])').click(function () {
    if (
      location.pathname.replace(/^\//, '') ==
        this.pathname.replace(/^\//, '') &&
      location.hostname == this.hostname
    ) {
      var target = $(this.hash);
      target = target.length ? target : $('[name=' + this.hash.slice(1) + ']');
      if (target.length) {
        $('html, body').animate(
          {
            scrollTop: target.offset().top - 80,
          },
          1000
        );
        return false;
      }
    }
  });

  // Add to cart functionality
  $('.add-to-cart').click(function (e) {
    e.preventDefault();
    var productId = $(this).data('product-id');
    var quantity =
      $(this).closest('.product-actions').find('.quantity-input').val() || 1;

    addToCart(productId, quantity);
  });

  // Quantity input controls
  $('.quantity-btn').click(function () {
    var input = $(this).siblings('.quantity-input');
    var currentVal = parseInt(input.val());

    if ($(this).hasClass('quantity-plus')) {
      input.val(currentVal + 1);
    } else if ($(this).hasClass('quantity-minus') && currentVal > 1) {
      input.val(currentVal - 1);
    }
  });

  // Search functionality
  $('#search-form').submit(function (e) {
    var query = $(this).find('input[name="q"]').val().trim();
    if (query.length < 2) {
      e.preventDefault();
      showAlert('Vui lòng nhập ít nhất 2 ký tự để tìm kiếm', 'warning');
    }
  });

  // Form validation
  $('.needs-validation').submit(function (e) {
    if (!this.checkValidity()) {
      e.preventDefault();
      e.stopPropagation();
    }
    $(this).addClass('was-validated');
  });

  // Image lazy loading
  if ('IntersectionObserver' in window) {
    const imageObserver = new IntersectionObserver((entries, observer) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          const img = entry.target;
          img.src = img.dataset.src;
          img.classList.remove('lazy');
          imageObserver.unobserve(img);
        }
      });
    });

    document.querySelectorAll('img[data-src]').forEach((img) => {
      imageObserver.observe(img);
    });
  }

  // Auto-hide alerts
  setTimeout(function () {
    $('.alert').fadeOut('slow');
  }, 5000);

  // Initialize animations
  initAnimations();
});

/**
 * Add product to cart
 */
function addToCart(productId, quantity) {
  showLoading();

  $.ajax({
    url: '/api/cart/add',
    method: 'POST',
    data: {
      productId: productId,
      quantity: quantity,
    },
    success: function (response) {
      hideLoading();
      showAlert('Đã thêm sản phẩm vào giỏ hàng!', 'success');
      updateCartCount(response.cartCount);
    },
    error: function (xhr) {
      hideLoading();
      var message = xhr.responseJSON
        ? xhr.responseJSON.message
        : 'Có lỗi xảy ra khi thêm sản phẩm vào giỏ hàng';
      showAlert(message, 'danger');
    },
  });
}

/**
 * Update cart count in header
 */
function updateCartCount(count) {
  $('.cart-count').text(count);
  $('.cart-count').addClass('animate__animated animate__bounce');

  setTimeout(function () {
    $('.cart-count').removeClass('animate__animated animate__bounce');
  }, 1000);
}

/**
 * Show loading spinner
 */
function showLoading() {
  if ($('#loading-overlay').length === 0) {
    $('body').append(`
            <div id="loading-overlay" class="position-fixed top-0 start-0 w-100 h-100 d-flex justify-content-center align-items-center" 
                 style="background: rgba(0,0,0,0.5); z-index: 9999;">
                <div class="spinner-border text-light" role="status">
                    <span class="visually-hidden">Loading...</span>
                </div>
            </div>
        `);
  }
}

/**
 * Hide loading spinner
 */
function hideLoading() {
  $('#loading-overlay').remove();
}

/**
 * Show alert message
 */
function showAlert(message, type) {
  var alertHtml = `
        <div class="alert alert-${type} alert-dismissible fade show position-fixed" 
             style="top: 20px; right: 20px; z-index: 9999; min-width: 300px;">
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    `;

  $('body').append(alertHtml);

  setTimeout(function () {
    $('.alert').fadeOut('slow', function () {
      $(this).remove();
    });
  }, 5000);
}

/**
 * Format currency
 */
function formatCurrency(amount) {
  return new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND',
  }).format(amount);
}

/**
 * Initialize animations
 */
function initAnimations() {
  // Intersection Observer for animations
  if ('IntersectionObserver' in window) {
    const animationObserver = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add('fade-in');
          }
        });
      },
      {
        threshold: 0.1,
      }
    );

    document.querySelectorAll('.card, .feature-item').forEach((el) => {
      animationObserver.observe(el);
    });
  }
}

/**
 * Product image zoom
 */
function initImageZoom() {
  $('.product-image').click(function () {
    var src = $(this).attr('src');
    var modalHtml = `
            <div class="modal fade" id="imageModal" tabindex="-1">
                <div class="modal-dialog modal-lg modal-dialog-centered">
                    <div class="modal-content">
                        <div class="modal-header">
                            <h5 class="modal-title">Hình ảnh sản phẩm</h5>
                            <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                        </div>
                        <div class="modal-body text-center">
                            <img src="${src}" class="img-fluid" alt="Product Image">
                        </div>
                    </div>
                </div>
            </div>
        `;

    $('body').append(modalHtml);
    $('#imageModal').modal('show');

    $('#imageModal').on('hidden.bs.modal', function () {
      $(this).remove();
    });
  });
}

/**
 * Search suggestions
 */
function initSearchSuggestions() {
  var searchInput = $('input[name="q"]');
  var suggestionsContainer = $(
    '<div class="search-suggestions position-absolute bg-white border rounded shadow"></div>'
  );

  searchInput.after(suggestionsContainer);

  searchInput.on('input', function () {
    var query = $(this).val().trim();

    if (query.length >= 2) {
      $.ajax({
        url: '/api/search/suggestions',
        method: 'GET',
        data: { q: query },
        success: function (suggestions) {
          showSuggestions(suggestions);
        },
      });
    } else {
      suggestionsContainer.hide();
    }
  });

  function showSuggestions(suggestions) {
    if (suggestions.length > 0) {
      var html = suggestions
        .map(
          (suggestion) =>
            `<div class="suggestion-item p-2 border-bottom cursor-pointer" data-suggestion="${suggestion}">${suggestion}</div>`
        )
        .join('');

      suggestionsContainer.html(html).show();

      $('.suggestion-item').click(function () {
        searchInput.val($(this).data('suggestion'));
        suggestionsContainer.hide();
        searchInput.closest('form').submit();
      });
    } else {
      suggestionsContainer.hide();
    }
  }

  // Hide suggestions when clicking outside
  $(document).click(function (e) {
    if (!$(e.target).closest('.search-suggestions, input[name="q"]').length) {
      suggestionsContainer.hide();
    }
  });
}

/**
 * Wishlist functionality
 */
function toggleWishlist(productId) {
  $.ajax({
    url: '/api/wishlist/toggle',
    method: 'POST',
    data: { productId: productId },
    success: function (response) {
      var icon = $(`[data-product-id="${productId}"] .wishlist-icon`);

      if (response.isInWishlist) {
        icon.removeClass('far').addClass('fas text-danger');
        showAlert('Đã thêm vào danh sách yêu thích!', 'success');
      } else {
        icon.removeClass('fas text-danger').addClass('far');
        showAlert('Đã xóa khỏi danh sách yêu thích!', 'info');
      }
    },
    error: function () {
      showAlert('Có lỗi xảy ra!', 'danger');
    },
  });
}

/**
 * Compare products functionality
 */
function addToCompare(productId) {
  $.ajax({
    url: '/api/compare/add',
    method: 'POST',
    data: { productId: productId },
    success: function (response) {
      showAlert('Đã thêm vào danh sách so sánh!', 'success');
      updateCompareCount(response.compareCount);
    },
    error: function () {
      showAlert('Có lỗi xảy ra!', 'danger');
    },
  });
}

/**
 * Update compare count
 */
function updateCompareCount(count) {
  $('.compare-count').text(count);
}

/**
 * Initialize all features
 */
$(document).ready(function () {
  initImageZoom();
  initSearchSuggestions();

  // Wishlist toggle
  $('.wishlist-toggle').click(function (e) {
    e.preventDefault();
    var productId = $(this).data('product-id');
    toggleWishlist(productId);
  });

  // Compare toggle
  $('.compare-toggle').click(function (e) {
    e.preventDefault();
    var productId = $(this).data('product-id');
    addToCompare(productId);
  });
});

