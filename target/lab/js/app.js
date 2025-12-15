let currentHumanPage = 0;
let currentCarPage = 0;
const pageSize = 2;
let allHumans = [];
let allCars = []; 
let displayedHumans = []; 
let displayedCars = []; 
let ws = null;

let humanFilters = {};
let carFilters = {};

const MOODS = ['SORROW', 'GLOOM', 'CALM', 'RAGE'];
const WEAPONS = ['PISTOL', 'SHOTGUN', 'RIFLE', 'MACHINE_GUN'];

function CheckboxPrompt(message, title = 'Подтверждение', defaultValue = false) {
    const overlay = document.createElement('div');
    overlay.style.cssText = `
        position: fixed;
        top: 0;
        left: 0;
        width: 100%;
        height: 100%;
        background: rgba(0,0,0,0.5);
        z-index: 10000;
        display: flex;
        justify-content: center;
        align-items: center;
    `;

    const modal = document.createElement('div');
    modal.style.cssText = `
        background: white;
        padding: 20px;
        border-radius: 8px;
        min-width: 300px;
        box-shadow: 0 4px 20px rgba(0,0,0,0.2);
    `;

    modal.innerHTML = `
        <h3 style="margin-top: 0;">${title}</h3>
        <p>${message}</p>
        <div style="margin: 15px 0;">
            <div style="margin: 10px 0; display: flex; align-items: center;">
                <input type="radio" name="yn" id="yes" value="yes" ${defaultValue ? 'checked' : ''}>
                <label for="yes" style="margin-left: 8px; cursor: pointer;">Yes</label>
            </div>
            <div style="margin: 10px 0; display: flex; align-items: center;">
                <input type="radio" name="yn" id="no" value="no" ${!defaultValue ? 'checked' : ''}>
                <label for="no" style="margin-left: 8px; cursor: pointer;">No</label>
            </div>
        </div>
        <div style="text-align: right; margin-top: 20px;">
            <button id="cancelBtn" style="margin-right: 10px; padding: 6px 12px;">Отмена</button>
            <button id="okBtn" style="padding: 6px 12px; background: #007bff; color: white; border: none; border-radius: 4px;">OK</button>
        </div>
    `;

    overlay.appendChild(modal);
    document.body.appendChild(overlay);

    const yesRadio = modal.querySelector('#yes');
    const noRadio = modal.querySelector('#no');
    const yesLabel = modal.querySelector('label[for="yes"]');
    const noLabel = modal.querySelector('label[for="no"]');
    const cancelBtn = modal.querySelector('#cancelBtn');
    const okBtn = modal.querySelector('#okBtn');

    yesLabel.onclick = () => yesRadio.checked = true;
    noLabel.onclick = () => noRadio.checked = true;

    return new Promise(resolve => {
        const handleClose = (result) => {
            document.body.removeChild(overlay);
            resolve(result);
        };

        cancelBtn.onclick = () => handleClose(false);
        
        okBtn.onclick = () => {
            const selected = modal.querySelector('input[name="yn"]:checked');
            handleClose(selected && selected.value === 'yes');
        };

        overlay.onclick = (e) => {
            if (e.target === overlay) handleClose(false);
        };

        const handleKeyDown = (e) => {
            if (e.key === 'Escape') handleClose(false);
            if (e.key === 'Enter') okBtn.click();
        };

        document.addEventListener('keydown', handleKeyDown);
        
        overlay.addEventListener('click', function tempHandler(e) {
            if (e.target === overlay) {
                document.removeEventListener('keydown', handleKeyDown);
                overlay.removeEventListener('click', tempHandler);
                handleClose(false);
            }
        });
    });
}

function connectWebSocket() {
    const wsUrl = 'ws://localhost:8080/lab/lab/ws/human-beings';
    
    console.log('Connecting WebSocket to:', wsUrl);
    
    ws = new WebSocket(wsUrl);
    
    ws.onopen = () => {
        console.log('WebSocket connected successfully');
        document.getElementById('status').textContent = '✓ Connected';
    };
    
    ws.onmessage = (event) => {
        console.log('WebSocket message received:', event.data);
        const data = JSON.parse(event.data);
        if (data.operation === 'CREATE' || data.operation === 'UPDATE' || data.operation === 'DELETE') {
            loadHumans();
            loadCars();
        }
    };
    
    ws.onerror = (error) => {
        console.error('WebSocket error:', error);
        document.getElementById('status').textContent = '✗ Connection failed';
    };
    
    ws.onclose = () => {
        console.log('WebSocket disconnected');
        document.getElementById('status').textContent = '';
        setTimeout(connectWebSocket, 3000);
    };
}

async function loadHumans() {
    try {
        const response = await fetch(`/lab/api/human-beings`);
        allHumans = await response.json();
        applyHumanSortAndFilter();
    } catch (error) {
        console.error(error);
    }
}

async function loadCars() {
    try {
        const response = await fetch(`/lab/api/cars`);
        allCars = await response.json();
        applyCarSortAndFilter();
    } catch (error) {
        console.error(error);
    }
}

function getNestedValue(obj, path) {
    if (!obj || !path) return undefined;
    
    return path.split('.').reduce((current, key) => {
        if (current === null || current === undefined) return undefined;
        return current[key];
    }, obj);
}

function compareValues(a, b, sortOrder) {
    if (a === null || a === undefined) a = '';
    if (b === null || b === undefined) b = '';
    
    if (typeof a === 'number' && typeof b === 'number') {
        return sortOrder === 'asc' ? a - b : b - a;
    }
    
    if (typeof a === 'boolean' && typeof b === 'boolean') {
        if (sortOrder === 'asc') {
            return (a === b) ? 0 : a ? 1 : -1;
        } else {
            return (a === b) ? 0 : a ? -1 : 1;
        }
    }
    
    a = String(a).toLowerCase();
    b = String(b).toLowerCase();
    
    if (sortOrder === 'asc') {
        return a.localeCompare(b);
    } else {
        return b.localeCompare(a);
    }
}

function applyHumanSortAndFilter() {
    let sortedArray = [...allHumans];
    
    if (humanFilters.sortField) {
        sortedArray.sort((a, b) => {
            let aValue = getNestedValue(a, humanFilters.sortField);
            let bValue = getNestedValue(b, humanFilters.sortField);
            
            return compareValues(aValue, bValue, humanFilters.sortOrder);
        });
    }
    
    allHumansSorted = sortedArray;
    
    const start = currentHumanPage * pageSize;
    const end = start + pageSize;
    displayedHumans = allHumansSorted.slice(start, end);
    
    renderHumanTable();
    updateHumanPagination();
}

function applyCarSortAndFilter() {
    let sortedArray = [...allCars];
    
    if (carFilters.sortField) {
        sortedArray.sort((a, b) => {
            let aValue = getNestedValue(a, carFilters.sortField);
            let bValue = getNestedValue(b, carFilters.sortField);
            
            return compareValues(aValue, bValue, carFilters.sortOrder);
        });
    }
    
    allCarsSorted = sortedArray;
    
    const start = currentCarPage * pageSize;
    const end = start + pageSize;
    displayedCars = allCarsSorted.slice(start, end);
    
    renderCarTable();
    updateCarPagination();
}

function sortHumanColumn(field) {
    if (humanFilters.sortField === field) {
        if (humanFilters.sortOrder === 'asc') {
            humanFilters.sortOrder = 'desc';
        } else {
            humanFilters = {};
        }
    } else {
        humanFilters.sortField = field;
        humanFilters.sortOrder = 'asc';
    }
    
    applyHumanSortAndFilter();
}

function sortCarColumn(field) {
    if (carFilters.sortField === field) {
        if (carFilters.sortOrder === 'asc') {
            carFilters.sortOrder = 'desc';
        } else {
            carFilters = {};
        }
    } else {
        carFilters.sortField = field;
        carFilters.sortOrder = 'asc';
    }

    applyCarSortAndFilter();
}

function updateHumanPagination() {
    const pageSpan = document.getElementById('human-page');
    const prevBtn = document.getElementById('prev-human');
    const nextBtn = document.getElementById('next-human');
    
    const sourceArray = humanFilters.sortField ? allHumansSorted : allHumans;
    const totalPages = Math.ceil(sourceArray.length / pageSize);
    
    if (pageSpan) pageSpan.textContent = `Page ${currentHumanPage + 1} of ${totalPages}`;
    if (prevBtn) prevBtn.disabled = currentHumanPage === 0;
    if (nextBtn) nextBtn.disabled = currentHumanPage >= totalPages - 1;
}

function updateCarPagination() {
    const pageSpan = document.getElementById('car-page');
    const prevBtn = document.getElementById('prev-car');
    const nextBtn = document.getElementById('next-car');
    
    const sourceArray = carFilters.sortField ? allCarsSorted : allCars;
    const totalPages = Math.ceil(sourceArray.length / pageSize);
    
    if (pageSpan) pageSpan.textContent = `Page ${currentCarPage + 1} of ${totalPages}`;
    if (prevBtn) prevBtn.disabled = currentCarPage === 0;
    if (nextBtn) nextBtn.disabled = currentCarPage >= totalPages - 1;
}

function renderHumanTable() {
    const tbody = document.getElementById('human-body');
    tbody.innerHTML = '';
    
    displayedHumans.forEach(human => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${human.id}</td>
            <td>${human.name}</td>
            <td>(${human.coordinates.x}, ${human.coordinates.y})</td>
            <td>${human.realHero ? 'Yes' : 'No'}</td>
            <td>${human.hasToothpick === null ? 'null' : human.hasToothpick ? 'Yes' : 'No'}</td>
            <td>${human.carName ? `${human.carColor} ${human.carName}` : 'None'}</td>
            <td>${human.mood || 'null'}</td>
            <td>${human.impactSpeed}</td>
            <td>${human.soundtrackName}</td>
            <td>${human.weaponType}</td>
            <td><button class="delete-btn" onclick="deleteHuman(${human.id})">✕</button></td>
        `;
        
        row.querySelectorAll('td').forEach((td, index) => {
            if (index !== 10) {
                td.onclick = () => editHumanCell(human.id, index, td.textContent, human);
            }
        });
        
        tbody.appendChild(row);
    });
}

function renderCarTable() {
    const tbody = document.getElementById('car-body');
    tbody.innerHTML = '';
    
    displayedCars.forEach(car => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${car.id}</td>
            <td>${car.cool === null ? 'null' : car.cool ? 'Yes' : 'No'}</td>
            <td>${car.color}</td>
            <td>${car.name}</td>
            <td>${car.ownerCount || 0}</td>
            <td><button class="delete-btn" onclick="deleteCar(${car.id})">✕</button></td>
        `;
        
        row.querySelectorAll('td').forEach((td, index) => {
            if (index !== 5) {
                td.onclick = () => editCarCell(car.id, index, td.textContent, car);
            }
        });
        
        tbody.appendChild(row);
    });
}

function editHumanCell(id, fieldIndex, currentValue, human) {
    const fieldNames = ['id', 'name', 'coordinates', 'realHero', 'hasToothpick', 'car', 'mood', 'impactSpeed', 'soundtrackName', 'weaponType'];
    const fieldName = fieldNames[fieldIndex];
    
    if (fieldName === 'id') return;
    
    if (fieldName === 'realHero' || fieldName === 'hasToothpick') {
        const currentBool = currentValue === 'Yes' ? true : currentValue === 'No' ? false : null;
        
        CheckboxPrompt(`Select ${fieldName}:`, fieldName, currentBool).then(result => {
            if (result === null) return;
            
            const newValue = result === true ? 'Yes' : result === false ? 'No' : 'null';
            if (newValue === currentValue) return;
            
            const updateData = {};
            updateData[fieldName] = result;
            
            fetch(`/lab/api/human-beings/${id}`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(updateData)
            })
            .then(response => {
                if (response.ok) {
                    loadHumans();
                } else {
                    alert('Error updating');
                }
            })
            .catch(error => {
                console.error('Error:', error);
                alert('Error updating');
            });
        });
        
        return; 
    }
    
    let newValue;
    
    if (fieldName === 'mood') {
        newValue = prompt(`Edit mood (available: ${MOODS.join(', ')}):`, currentValue);
    } else if (fieldName === 'weaponType') {
        newValue = prompt(`Edit weapon (available: ${WEAPONS.join(', ')}):`, currentValue);
    } else if (fieldName === 'coordinates') {
        newValue = prompt(`Edit coordinates (format: x, y):`, currentValue);
    } else if (fieldName === 'car') {
        const carIds = allCars.map(c => c.id).join(', ');
        const currentCarId = human.car ? human.car.id.toString() : 'none';
        newValue = prompt(`Edit car. Available IDs: ${carIds}\nEnter car ID or 'none':`, currentCarId);
    } else {
        newValue = prompt(`Edit ${fieldName}:`, currentValue);
    }
    
    if (newValue === null || newValue === currentValue) return;
    
    const updateData = {};
    
    if (fieldName === 'coordinates') {
        const coords = newValue.match(/-?\d+(\.\d+)?/g);
        if (coords && coords.length === 2) {
            updateData.coordinates = {
                x: parseFloat(coords[0]),
                y: parseInt(coords[1])
            };
        } else {
            alert('Invalid coordinates format. Use: x, y');
            return;
        }
    } else if (fieldName === 'impactSpeed') {
        updateData[fieldName] = parseFloat(newValue);
    } else if (fieldName === 'car') {
        if (newValue.toLowerCase() === 'none') {
            updateData.carId = null;
        } else {
            const carId = parseInt(newValue);
            if (isNaN(carId)) {
                alert('Invalid car ID. Please enter a number.');
                return;
            }
            
            const carExists = allCars.some(c => c.id === carId);
            if (!carExists) {
                alert('Car not found. Please select from available IDs.');
                return;
            }
            
            updateData.carId = carId;
        }
    } else if (fieldName === 'mood') {
        updateData[fieldName] = newValue === 'null' ? null : newValue;
    } else {
        updateData[fieldName] = newValue;
    }
    
    fetch(`/lab/api/human-beings/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(updateData)
    })
    .then(response => {
        if (response.ok) {
            loadHumans();
            if (fieldName === 'car') {
                loadCars();
            }
        } else {
            alert('Error updating');
        }
    })
    .catch(error => {
        console.error('Error:', error);
        alert('Error updating');
    });
}

function editCarCell(id, fieldIndex, currentValue, car) {
    const fieldNames = ['id', 'cool', 'color', 'name', 'ownerCount'];
    const fieldName = fieldNames[fieldIndex];
    
    if (fieldName === 'id' || fieldName === 'ownerCount') return;
    
    if (fieldName === 'cool') {
        CheckboxPrompt("Select cool:", "Cool", currentValue === 'Yes').then(result => {
            console.log("Checkbox prompt result:", result);
            
            if (result === null) return; 
            
            const newValue = result ? "Yes" : "No";
            
            if (newValue === currentValue) return;
            
            const updateData = {};
            updateData[fieldName] = result; 
            
            fetch(`/lab/api/cars/${id}`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(updateData)
            }).then(() => loadCars());
        });
    } else {
        const newValue = prompt(`Edit ${fieldName}:`, currentValue);
        if (newValue === null || newValue === currentValue) return;
        
        const updateData = {};
        updateData[fieldName] = newValue;
        
        fetch(`/lab/api/cars/${id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(updateData)
        }).then(() => loadCars());
    }
}

function addNewHuman() {
    const name = prompt('Name:');
    if (!name) return;
    
    const coords = prompt('Coordinates (format: x, y):');
    if (!coords) return;
    
    const coordMatch = coords.match(/-?\d+(\.\d+)?/g);
    if (!coordMatch || coordMatch.length !== 2) {
        alert('Invalid coordinates format');
        return;
    }
    
    const weapon = prompt(`Weapon type:\n${WEAPONS.join('\n')}`);
    if (!weapon || !WEAPONS.includes(weapon)) {
        alert('Invalid weapon');
        return;
    }
    
    const soundtrack = prompt('Soundtrack name:');
    if (!soundtrack) {
        alert('Soundtrack required');
        return;
    }
    
    fetch('/lab/api/human-beings', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            name: name,
            coordinates: { x: parseFloat(coordMatch[0]), y: parseInt(coordMatch[1]) },
            weaponType: weapon,
            soundtrackName: soundtrack
        })
    }).then(() => loadHumans());
}

function addNewCar() {
    const color = prompt('Color:');
    if (!color) return;
    
    const name = prompt('Name:');
    if (!name) return;
    
    const coolOptions = ['Yes', 'No', 'null'];
    const cool = prompt(`Cool:\n${coolOptions.join('\n')}`, 'null');
    if (!cool || !coolOptions.includes(cool)) {
        alert('Invalid cool value');
        return;
    }
    
    fetch('/lab/api/cars', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            color: color,
            name: name,
            cool: cool === 'Yes' ? true : cool === 'No' ? false : null
        })
    }).then(() => loadCars());
}

function prevHumanPage() {
    if (currentHumanPage > 0) {
        currentHumanPage--;
        applyHumanSortAndFilter();
    }
}

function nextHumanPage() {
    const totalPages = Math.ceil(allHumans.length / pageSize);
    if (currentHumanPage < totalPages - 1) {
        currentHumanPage++;
        applyHumanSortAndFilter();
    }
}

function prevCarPage() {
    if (currentCarPage > 0) {
        currentCarPage--;
        applyCarSortAndFilter();
    }
}

function nextCarPage() {
    const totalPages = Math.ceil(allCars.length / pageSize);
    if (currentCarPage < totalPages - 1) {
        currentCarPage++;
        applyCarSortAndFilter();
    }
}

function updateHumanPagination() {
    const pageSpan = document.getElementById('human-page');
    const prevBtn = document.getElementById('prev-human');
    const nextBtn = document.getElementById('next-human');
    const totalPages = Math.ceil(allHumans.length / pageSize);
    
    if (pageSpan) pageSpan.textContent = `Page ${currentHumanPage + 1} of ${totalPages}`;
    if (prevBtn) prevBtn.disabled = currentHumanPage === 0;
    if (nextBtn) nextBtn.disabled = currentHumanPage >= totalPages - 1;
}

function updateCarPagination() {
    const pageSpan = document.getElementById('car-page');
    const prevBtn = document.getElementById('prev-car');
    const nextBtn = document.getElementById('next-car');
    const totalPages = Math.ceil(allCars.length / pageSize);
    
    if (pageSpan) pageSpan.textContent = `Page ${currentCarPage + 1} of ${totalPages}`;
    if (prevBtn) prevBtn.disabled = currentCarPage === 0;
    if (nextBtn) nextBtn.disabled = currentCarPage >= totalPages - 1;
}

async function ladaKalina(){
    try {
        fetch('/lab/api/human-beings/assign-red-lada-kalina', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' }
    }).then(() => loadHumans());
    } catch (error) {
        console.error(error);
    }
}

async function deleteTothpick(){
    try {
        fetch('/lab/api/human-beings/heroes-without-toothpicks', {
        method: 'DELETE',
        headers: { 'Content-Type': 'application/json' }
    }).then(() => loadHumans());
    } catch (error) {
        console.error(error);
    }
}

function clearAllFilters() {
    humanFilters = {};
    carFilters = {};
    currentHumanPage = 0;
    currentCarPage = 0;
    loadHumans();
    loadCars();
}

function sortHumanColumn(field) {
    if (humanFilters.sortField === field) {
        if (humanFilters.sortOrder === 'asc') {
            humanFilters.sortOrder = 'desc';
        } else {
            humanFilters = {};
        }
    } else {
        humanFilters.sortField = field;
        humanFilters.sortOrder = 'asc';
    }
    currentHumanPage = 0;
    applyHumanSortAndFilter();
}

function sortCarColumn(field) {
    if (carFilters.sortField === field) {
        if (carFilters.sortOrder === 'asc') {
            carFilters.sortOrder = 'desc';
        } else {
            carFilters = {};
        }
    } else {
        carFilters.sortField = field;
        carFilters.sortOrder = 'asc';
    }
    currentCarPage = 0;
    applyCarSortAndFilter();
}

async function deleteByImpactSpeed() {
    const speedInput = document.getElementById('delete-speed');
    const speed = parseFloat(speedInput.value);
    
    if (isNaN(speed)) {
        alert('Please enter a valid number for impact speed');
        return;
    }
    
    if (!confirm(`Delete human with impact speed = ${speed}?`)) {
        return;
    }
    
    try {
        const response = await fetch(`/lab/api/human-beings/by-impact-speed/${speed}`, {
            method: 'DELETE',
            headers: { 'Content-Type': 'application/json' }
        });
        
        if (response.ok) {
            const result = await response.json();
            alert(`Successfully deleted human: ${JSON.stringify(result)}`);
            loadHumans();
            speedInput.value = '';
        } else {
            const error = await response.json();
            alert(`Error: ${error.error || 'Failed to delete'}`);
        }
    } catch (error) {
        console.error('Error deleting by impact speed:', error);
        alert('Error deleting human');
    }
}


async function deleteHuman(id) {
    if (!confirm('Delete this human?')) return;
    
    try {
        await fetch(`/lab/api/human-beings/${id}`, { method: 'DELETE' });
        loadHumans();
    } catch (error) {
        alert('Error deleting human');
    }
}

async function deleteCar(id) {
    if (!confirm('Delete this car?')) return;
    
    try {
        await fetch(`/lab/api/cars/${id}`, { method: 'DELETE' });
        loadCars();
    } catch (error) {
        alert('Error deleting car');
    }
}

window.onload = () => {
    connectWebSocket();
    loadHumans();
    loadCars();
};