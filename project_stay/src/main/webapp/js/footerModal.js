let legal_modal_background = document.querySelector('.legal_modal_background');
let legalModalBoxes = document.querySelectorAll('.legal-modal-box');

// 모달 열기
function openModal(num) {
	legal_modal_background.classList.add('active');
	legalModalBoxes[num].classList.add('active');
}

// 모달 닫기
function closeModal() {
	legal_modal_background.classList.remove('active');
	for (let i = 0; i < legalModalBoxes.length; i++) {
		legalModalBoxes[i].classList.remove('active');
	}
}