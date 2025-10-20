// Tab switching functionality
function showTab(tabName) {
    // Hide all tabs
    const tabs = document.querySelectorAll('.tab-content');
    tabs.forEach(tab => tab.classList.remove('active'));

    // Remove active class from all buttons
    const buttons = document.querySelectorAll('.tab-button');
    buttons.forEach(button => button.classList.remove('active'));

    // Show selected tab
    const selectedTab = document.getElementById(`${tabName}-tab`);
    if (selectedTab) {
        selectedTab.classList.add('active');
    }

    // Activate clicked button
    event.target.classList.add('active');
}

// Show file name when selected
document.getElementById('certFile')?.addEventListener('change', function(e) {
    const fileName = e.target.files[0]?.name || 'No file selected';
    document.getElementById('certFileName').textContent = fileName;
});

// Certificate Upload Form Handler
document.getElementById('uploadForm')?.addEventListener('submit', async function(e) {
    e.preventDefault();

    const form = e.target;
    const submitBtn = form.querySelector('button[type="submit"]');
    const btnText = submitBtn.querySelector('.btn-text');
    const spinner = submitBtn.querySelector('.spinner');
    const resultBox = document.getElementById('uploadResult');

    // Disable button and show spinner
    submitBtn.disabled = true;
    btnText.textContent = 'Uploading...';
    spinner.style.display = 'inline-block';
    resultBox.style.display = 'none';

    try {
        const formData = new FormData(form);

        const response = await fetch('/uploadFile', {
            method: 'POST',
            body: formData
        });

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }

        const data = await response.json();

        // Show success result
        resultBox.className = 'result-box success';
        resultBox.innerHTML = `
            <h3>Certificate Uploaded Successfully!</h3>
            <p><strong>Email:</strong> ${data.email || 'N/A'}</p>
            <p><strong>Issue Date:</strong> ${data.issueDate || 'N/A'}</p>
            <p><strong>Expiration Date:</strong> ${data.expirationDate || 'N/A'}</p>
            <p><strong>Certificate Path:</strong> ${data.certPfxPath || 'N/A'}</p>
        `;
        resultBox.style.display = 'block';

        // Reset form
        form.reset();
        document.getElementById('certFileName').textContent = 'No file selected';

    } catch (error) {
        console.error('Upload error:', error);
        resultBox.className = 'result-box error';
        resultBox.innerHTML = `
            <h3>Upload Failed</h3>
            <p>${error.message || 'An error occurred while uploading the certificate. Please check your file and credentials.'}</p>
        `;
        resultBox.style.display = 'block';
    } finally {
        // Re-enable button and hide spinner
        submitBtn.disabled = false;
        btnText.textContent = 'Upload Certificate';
        spinner.style.display = 'none';
    }
});

// Document Signing Form Handler
document.getElementById('signForm')?.addEventListener('submit', async function(e) {
    e.preventDefault();

    const form = e.target;
    const submitBtn = form.querySelector('button[type="submit"]');
    const btnText = submitBtn.querySelector('.btn-text');
    const spinner = submitBtn.querySelector('.spinner');
    const resultBox = document.getElementById('signResult');

    // Disable button and show spinner
    submitBtn.disabled = true;
    btnText.textContent = 'Signing Document...';
    spinner.style.display = 'inline-block';
    resultBox.style.display = 'none';

    try {
        // Collect form data
        const formData = {
            pfxPath: form.pfxPath.value,
            pwd: form.pwd.value,
            docPath: form.docPath.value,
            imgPath: form.imgPath.value,
            rootCaCertPath: form.rootCaCertPath.value,
            CaCertPath: form.CaCertPath.value,
            CRLsRepoPath: form.CRLsRepoPath.value,
            keyword: form.keyword.value,
            docID: form.docID.value,
            SignerID: form.SignerID.value,
            isSigner_Text_Shown: form.isSigner_Text_Shown.checked
        };

        const response = await fetch('/sign', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(formData)
        });

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }

        const data = await response.json();

        // Check if signing was successful
        if (data.result === 'Signed') {
            resultBox.className = 'result-box success';
            resultBox.innerHTML = `
                <h3>Document Signed Successfully!</h3>
                <p>Your document has been digitally signed and saved.</p>
                <p><strong>Document ID:</strong> ${formData.docID}</p>
                <p><strong>Signer ID:</strong> ${formData.SignerID}</p>
            `;
        } else if (data.ERROR) {
            throw new Error(data.ERROR.message || 'Signing failed');
        } else if (data.Response) {
            throw new Error(data.Response);
        } else {
            throw new Error('Unknown error occurred during signing');
        }

        resultBox.style.display = 'block';

    } catch (error) {
        console.error('Signing error:', error);
        resultBox.className = 'result-box error';
        resultBox.innerHTML = `
            <h3>Signing Failed</h3>
            <p>${error.message || 'An error occurred while signing the document. Please check your inputs and paths.'}</p>
        `;
        resultBox.style.display = 'block';
    } finally {
        // Re-enable button and hide spinner
        submitBtn.disabled = false;
        btnText.textContent = 'Sign Document';
        spinner.style.display = 'none';
    }
});

// Utility function to validate file paths (basic validation)
function validatePath(path) {
    return path && path.trim().length > 0;
}

// Add input validation feedback
const inputs = document.querySelectorAll('input[type="text"], input[type="password"]');
inputs.forEach(input => {
    input.addEventListener('blur', function() {
        if (this.hasAttribute('required') && !this.value.trim()) {
            this.style.borderColor = 'var(--error-color)';
        } else {
            this.style.borderColor = 'var(--border-color)';
        }
    });

    input.addEventListener('focus', function() {
        this.style.borderColor = 'var(--primary-color)';
    });
});

// Show initial message
console.log('PKI Document Signing System - Frontend Loaded');
console.log('Ready to upload certificates and sign documents');
